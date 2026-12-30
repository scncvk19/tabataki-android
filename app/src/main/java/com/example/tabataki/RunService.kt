package com.example.tabataki

import android.Manifest
import android.app.*
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.os.SystemClock
import android.os.PowerManager
import androidx.compose.runtime.*
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat

fun Context.preciseLocation() =
    ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) ==
        PackageManager.PERMISSION_GRANTED

// Only the active workout owns a tracker. All callbacks run on the main thread.
class RunTracker {
    var meters by mutableFloatStateOf(0f)
        private set
    var seconds by mutableIntStateOf(0)
        private set
    var unavailable by mutableStateOf(false)
    private var lastTick = 0L
    var measuring by mutableStateOf(false)
        private set
    private var anchor: Location? = null
    private var since = 0L
    private var refresh: (() -> Unit)? = null

    fun attach(callback: (() -> Unit)?) {
        refresh = callback
        callback?.invoke()
    }

    fun updateState(running: Boolean, inRunBlock: Boolean) {
        val enabled = running && inRunBlock
        if (measuring == enabled) return
        measuring = enabled
        lastTick = SystemClock.elapsedRealtime()
        anchor = null
        since = SystemClock.elapsedRealtimeNanos()
        refresh?.invoke()
    }

    fun tick() {
        lastTick = SystemClock.elapsedRealtime()
        if (measuring) seconds++
    }

    fun fix(point: Location) {
        // A queued location may arrive before the first timer callback after sleep.
        if (SystemClock.elapsedRealtime() - lastTick > MAX_TICK_GAP_MS) return
        if (!measuring || !point.hasAccuracy() || point.accuracy > 25f ||
            point.elapsedRealtimeNanos < since) return
        val last = anchor
        if (last != null) {
            val elapsed = (point.elapsedRealtimeNanos - last.elapsedRealtimeNanos) / 1e9f
            if (elapsed <= 0f) return
            val distance = last.distanceTo(point)
            if (elapsed <= 20f) {
                if (!acceptedStep(distance, elapsed, maxOf(last.accuracy, point.accuracy))) return
                meters += distance
            }
        }
        anchor = point
    }
}

// One instance per uninterrupted workout segment. A lock immediately after Start
// can reach onStop before Android calls onStartCommand. Wait for the result.
internal class WorkoutBackground(val run: RunTracker?, val language: Language, private val pause: () -> Unit) {
    val id = java.util.UUID.randomUUID().toString()
    var failed by mutableStateOf(false)
        private set
    private var hidden = false

    fun visibilityChanged(visible: Boolean) {
        hidden = !visible
        if (hidden && failed) pause()
    }

    fun unavailable() {
        failed = true
        run?.unavailable = true
        if (hidden) pause()
    }
}

// Separate manifest entries keep the location service and its permission checks
// out of timer-only workouts. Both services run in the activity's process.
class TimerService : WorkoutService()

abstract class WorkoutService : Service() {
    companion object {
        private const val SEGMENT = "workout_segment"
        private var active: WorkoutBackground? = null

        private fun intent(context: Context, segment: WorkoutBackground) =
            Intent(context, if (segment.run == null) TimerService::class.java else RunService::class.java)

        internal fun start(context: Context, segment: WorkoutBackground) {
            active = segment
            try {
                // Start and Resume are visible user actions. A cancelled start
                // can exit without a foreground-service promotion deadline.
                checkNotNull(context.startService(intent(context, segment).putExtra(SEGMENT, segment.id)))
            } catch (_: RuntimeException) {
                active = null
                segment.unavailable()
            }
        }

        internal fun finish(context: Context, segment: WorkoutBackground) {
            segment.run?.updateState(running = false, inRunBlock = false)
            segment.run?.attach(null)
            if (active === segment) {
                active = null
                context.stopService(intent(context, segment))
            }
        }
    }

    private var owner: WorkoutBackground? = null
    private var wakeLock: PowerManager.WakeLock? = null

    protected open fun startTracking(run: RunTracker) = Unit
    protected open fun stopTracking() = Unit

    private fun release() {
        // A resumed workout reuses the GPS tracker, never detach its new callback.
        if (owner === active) owner?.run?.attach(null)
        stopTracking()
        wakeLock?.let { if (it.isHeld) it.release() }
        wakeLock = null
        owner = null
    }

    override fun onBind(intent: Intent?) = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val segment = active
        // A queued Start may arrive after Stop and Resume on the same service.
        if (segment == null || intent?.getStringExtra(SEGMENT) != segment.id ||
            (segment.run != null) != (this is RunService)) {
            stopSelf(startId)
            return START_NOT_STICKY
        }
        if (owner === segment) return START_NOT_STICKY
        release()
        owner = segment
        val gps = segment.run != null
        try {
            if (gps && !preciseLocation()) throw SecurityException()
            val channel = if (gps) "run" else "timer"
            val label = if (gps) "GPS" else segment.language.text("timer_active")
            if (Build.VERSION.SDK_INT >= 26) {
                getSystemService(NotificationManager::class.java)?.createNotificationChannel(
                    NotificationChannel(channel, label, NotificationManager.IMPORTANCE_LOW)
                )
            }
            val open = PendingIntent.getActivity(this, 0,
                Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
                PendingIntent.FLAG_IMMUTABLE)
            val note = NotificationCompat.Builder(this, channel)
                .setContentTitle("Tabataki · $label")
                .setSmallIcon(if (gps) android.R.drawable.ic_menu_mylocation else android.R.drawable.ic_lock_idle_alarm)
                .setContentIntent(open).setOngoing(true).build()
            startForeground(if (gps) 23 else 24, note)
            val power = checkNotNull(getSystemService(PowerManager::class.java))
            wakeLock = power.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "Tabataki:Workout").apply {
                setReferenceCounted(false)
                acquire(90L * 60 * 1000)
            }
            segment.run?.let { startTracking(it) }
        } catch (_: RuntimeException) {
            release()
            active = null
            segment.unavailable()
            stopSelf(startId)
        }
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        val segment = owner
        release()
        if (segment != null && active === segment) {
            active = null
            segment.unavailable()
        }
        super.onDestroy()
    }
}

class RunService : WorkoutService(), LocationListener {
    private val manager by lazy { getSystemService(LocationManager::class.java) }
    private var tracker: RunTracker? = null

    override fun startTracking(run: RunTracker) {
        tracker = run
        run.attach { update(run) }
    }

    override fun stopTracking() {
        tracker = null
        runCatching { manager?.removeUpdates(this) }
    }

    private fun update(tracker: RunTracker) {
        try {
            val gps = manager ?: error("No location provider")
            gps.removeUpdates(this)
            if (tracker.measuring) {
                if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED)
                    throw SecurityException()
                tracker.unavailable = !gps.isProviderEnabled(LocationManager.GPS_PROVIDER)
                gps.requestLocationUpdates(LocationManager.GPS_PROVIDER, 1000L, 0f, this)
            }
        } catch (_: RuntimeException) {
            tracker.unavailable = true
        }
    }

    override fun onLocationChanged(location: Location) { tracker?.fix(location) }
    override fun onProviderDisabled(provider: String) { tracker?.unavailable = true }
    override fun onProviderEnabled(provider: String) { tracker?.unavailable = false }
    @Deprecated("Required below API 30")
    override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) = Unit
}
