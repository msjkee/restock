package com.griffith.restock

import org.junit.Assert.*
import org.junit.Test

class ShakeDetectorTest {
    @Test fun stationaryDeviceDoesNotTrigger() {
        val detector = ShakeDetector()
        for (time in 0L..2000L step 20) {
            assertFalse(detector.update(0.1f, 0f, 9.81f, time))
        }
    }

    @Test fun quickMovementAlongXTriggersBelowOldThreshold() {
        val detector = ShakeDetector()
        assertFalse(detector.update(0f, 0f, 9.81f, 0))
        assertTrue(detector.update(4f, 0f, 9.81f, 20))
        assertFalse(detector.update(-4f, 0f, 9.81f, 40))
        assertFalse(detector.update(0f, 0f, 9.81f, 1500))
        assertTrue(detector.update(-4f, 0f, 9.81f, 1540))
    }

    @Test fun movementAlongOtherAxesAlsoTriggers() {
        for (axis in 0..2) {
            val detector = ShakeDetector()
            assertFalse(detector.update(0f, 0f, 9.81f, 0))
            assertTrue(detector.update(
                if (axis == 0) -4f else 0f,
                if (axis == 1) 4f else 0f,
                if (axis == 2) 14f else 9.81f,
                20
            ))
        }
    }

    @Test fun slowMovementAndSmallNoiseDoNotTrigger() {
        val detector = ShakeDetector()
        for (step in 0..30) {
            assertFalse(detector.update(step * 0.2f, 0f, 9.81f, step * 20L))
        }
    }

    @Test fun initialReadingAndGapDoNotTrigger() {
        val detector = ShakeDetector()
        assertFalse(detector.update(10f, 0f, 0f, 0))
        assertFalse(detector.update(-10f, 0f, 0f, 1000))
        assertFalse(detector.update(-10f, 0f, 0f, 1020))
    }

    @Test fun holdingAnAccelerationDoesNotRepeat() {
        val detector = ShakeDetector()
        detector.update(0f, 0f, 9.81f, 0)
        assertTrue(detector.update(4f, 0f, 9.81f, 20))
        for (time in 40L..3000L step 20) {
            assertFalse(detector.update(4f, 0f, 9.81f, time))
        }
    }
}
