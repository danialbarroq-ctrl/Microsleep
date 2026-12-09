package com.example.microsleep.detection

import android.graphics.PointF
import kotlin.math.hypot

object EarCalculator {
    /**
     * Calculates Eye Aspect Ratio (EAR) given eye landmark points.
     * Standard EAR formula:
     *        ||p2 - p6|| + ||p3 - p5||
     * EAR = ---------------------------
     *            2 * ||p1 - p4||
     */
    fun calculateEAR(
        p1: PointF, // outer corner
        p2: PointF, // upper eyelid 1
        p3: PointF, // upper eyelid 2
        p4: PointF, // inner corner
        p5: PointF, // lower eyelid 2
        p6: PointF  // lower eyelid 1
    ): Float {
        val vertical1 = hypot((p2.x - p6.x).toDouble(), (p2.y - p6.y).toDouble())
        val vertical2 = hypot((p3.x - p5.x).toDouble(), (p3.y - p5.y).toDouble())
        val horizontal = hypot((p1.x - p4.x).toDouble(), (p1.y - p4.y).toDouble())

        if (horizontal == 0.0) return 0.3f
        return ((vertical1 + vertical2) / (2.0 * horizontal)).toFloat()
    }
}
