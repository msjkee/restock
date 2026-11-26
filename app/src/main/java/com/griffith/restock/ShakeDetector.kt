package com.griffith.restock

// Two strong movements close together count as a shake.
class ShakeDetector {
    private var firstMovement: Long? = null
    private var lastShake: Long? = null

    fun update(x: Float, y: Float, z: Float, timeMs: Long): Boolean {
        val forceSquared = (x * x + y * y + z * z) / (9.81f * 9.81f)
        if (forceSquared < 2.7f * 2.7f) return false
        if (lastShake?.let { timeMs - it < 1500 } == true) return false
        val first = firstMovement
        if (first == null || timeMs - first > 500) {
            firstMovement = timeMs
            return false
        }
        if (timeMs - first < 100) return false
        lastShake = timeMs
        firstMovement = null
        return true
    }
}
