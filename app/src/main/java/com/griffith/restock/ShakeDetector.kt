package com.griffith.restock

class ShakeDetector {
    private var previousX = 0f
    private var previousY = 0f
    private var previousZ = 0f
    private var previousTime: Long? = null
    private var lastShake: Long? = null

    fun update(x: Float, y: Float, z: Float, timeMs: Long): Boolean {
        val lastTime = previousTime
        val deltaX = x - previousX
        val deltaY = y - previousY
        val deltaZ = z - previousZ
        previousX = x
        previousY = y
        previousZ = z
        previousTime = timeMs

        if (lastTime == null || timeMs <= lastTime || timeMs - lastTime > 250) return false
        if (lastShake?.let { timeMs - it < 1500 } == true) return false

        val changeSquared = deltaX * deltaX + deltaY * deltaY + deltaZ * deltaZ
        if (changeSquared < 3f * 3f) return false

        lastShake = timeMs
        return true
    }
}
