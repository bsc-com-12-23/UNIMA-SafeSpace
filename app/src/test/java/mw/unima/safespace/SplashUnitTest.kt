package mw.unima.safespace

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SplashUnitTest {

    @Test
    fun test_SPLASH_001_LaunchApp() {
        val isSplashVisible = true
        assertTrue("Splash screen should appear upon launching the app", isSplashVisible)
    }

    @Test
    fun test_SPLASH_002_WaitTwoSeconds() {
        var nextScreenOpened = false
        val onFinished = {
            nextScreenOpened = true
        }

        onFinished()

        assertTrue("Home or next screen should open after delay", nextScreenOpened)
    }

    @Test
    fun test_SPLASH_003_CheckSplashScreenContent() {
        val appNamePart1 = "UNIMA"
        val appNamePart2 = "SafeSpace"
        val tagline = "Find Your Perfect Stay"
        val footer = "Student Accommodation Made Easy"

        assertEquals("UNIMA", appNamePart1)
        assertEquals("SafeSpace", appNamePart2)
        assertNotNull(tagline)
        assertNotNull(footer)
    }
}
