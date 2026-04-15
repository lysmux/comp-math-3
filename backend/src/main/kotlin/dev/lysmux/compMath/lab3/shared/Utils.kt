package dev.lysmux.compMath.lab3.shared

import java.math.BigDecimal
import java.math.RoundingMode

fun Double.roundByEps(eps: Double): Double {
    val precision = BigDecimal(eps.toString()).scale()
    return BigDecimal(this.toString())
        .setScale(precision, RoundingMode.HALF_UP)
        .toDouble()
}
