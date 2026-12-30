package com.example.tabataki

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ApplicationIdInstrumentedTest {
    @Test
    fun previewIsIsolatedFromRelease() {
        val appContext = InstrumentationRegistry.getInstrumentation().targetContext
        assertEquals("io.github.scncvk19.tabataki.preview", appContext.packageName)
    }
}
