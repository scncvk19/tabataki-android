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
    var measuring by mutableStateOf(false)
        private set
    private var anchor: Location? = null
    private var since = 0L
    private var refresh: (() -> Unit)? = null

    fun attach(callback: (() -> Unit)?) {
        refresh = callback
        callback?.invoke()
    }

    fun measure(enabled: Boolean) {
        if (measuring == enabled) return
        measuring = enabled
        anchor = null
        since = SystemClock.elapsedRealtimeNanos()
        refresh?.invoke()
    }

    fun tick() {
        if (measuring) seconds++
    }

    fun fix(point: Location) {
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

class RunService : Service(), LocationListener {
    companion object {
        private var active: RunTracker? = null

        fun start(context: Context, tracker: RunTracker) {
            active = tracker
            try {
                ContextCompat.startForegroundService(context, Intent(context, RunService::class.java))
            } catch (_: RuntimeException) {
                tracker.unavailable = true
                active = null
            }
        }

        fun finish(context: Context, tracker: RunTracker) {
            tracker.measure(false)
            if (active === tracker) {
                active = null
                context.stopService(Intent(context, RunService::class.java))
            }
        }
    }

    private val manager by lazy { getSystemService(LocationManager::class.java) }
    private var owner: RunTracker? = null

    override fun onBind(intent: Intent?) = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        owner?.attach(null)
        owner = active
        val tracker = owner
        if (tracker == null || !preciseLocation()) {
            tracker?.unavailable = true
            stopSelf()
            return START_NOT_STICKY
        }
        try {
            val channel = "run"
            if (Build.VERSION.SDK_INT >= 26) {
                getSystemService(NotificationManager::class.java)?.createNotificationChannel(
                    NotificationChannel(channel, "GPS", NotificationManager.IMPORTANCE_LOW)
                )
            }
            val open = PendingIntent.getActivity(this, 0,
                Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
                PendingIntent.FLAG_IMMUTABLE)
            val note = NotificationCompat.Builder(this, channel)
                .setContentTitle("Tabataki · GPS")
                .setSmallIcon(android.R.drawable.ic_menu_mylocation)
                .setContentIntent(open).setOngoing(true).build()
            startForeground(23, note)
            tracker.attach { update(tracker) }
        } catch (_: RuntimeException) {
            tracker.unavailable = true
            stopSelf()
        }
        return START_NOT_STICKY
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

    override fun onLocationChanged(location: Location) { owner?.fix(location) }
    override fun onProviderDisabled(provider: String) { owner?.unavailable = true }
    override fun onProviderEnabled(provider: String) { owner?.unavailable = false }
    @Deprecated("Required below API 30")
    override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) = Unit

    override fun onDestroy() {
        owner?.attach(null)
        runCatching { manager?.removeUpdates(this) }
        super.onDestroy()
    }
}
