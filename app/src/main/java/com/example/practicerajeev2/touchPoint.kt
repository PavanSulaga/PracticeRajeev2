package com.example.practicerajeev2

import kotlin.math.atan2

/**
 * Converts an (x,y) touch point into an angle (0–360°),
 * where 0° is at 12 o’clock and angles increase clockwise.
 */
fun touchPointToAngle(
    width: Float,
    height: Float,
    touchX: Float,
    touchY: Float,
    chartDegrees: Float = 360f
): Float {
    val centerX = width  / 2f
    val centerY = height / 2f
    val dx = touchX - centerX
    val dy = touchY - centerY

    // atan2 and Math.toDegrees both work in Double, so convert your floats:
    val rad = atan2(dy.toDouble(), dx.toDouble())             // returns radians as Double
    var deg = Math.toDegrees(rad) + 90.0                      // 0° at 12 o'clock
    if (deg < 0.0) deg += chartDegrees.toDouble()             // normalize to [0, chartDegrees)
    return deg.toFloat()
}