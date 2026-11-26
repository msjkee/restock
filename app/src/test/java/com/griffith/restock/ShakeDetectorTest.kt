package com.griffith.restock

import org.junit.Assert.*
import org.junit.Test

class ShakeDetectorTest {
    @Test fun stationaryDeviceDoesNotTrigger() {
        val detector = ShakeDetector()
        for (time in 0L..2000L step 50) assertFalse(detector.update(0f, 0f, 9.81f, time))
    }

    @Test fun requiresTwoMovementsAndDebounces() {
        val detector = ShakeDetector()
        assertFalse(detector.update(30f, 0f, 0f, 0))
        assertFalse(detector.update(30f, 0f, 0f, 40))
        assertTrue(detector.update(-30f, 0f, 0f, 150))
        assertFalse(detector.update(30f, 0f, 0f, 300))
        assertFalse(detector.update(30f, 0f, 0f, 1800))
        assertTrue(detector.update(-30f, 0f, 0f, 1950))
    }

    @Test fun separatedMovementsDoNotCountAsShake() {
        val detector = ShakeDetector()
        assertFalse(detector.update(30f, 0f, 0f, 0))
        assertFalse(detector.update(30f, 0f, 0f, 800))
    }
}
