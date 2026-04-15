package dev.lysmux.compMath.lab3.domain

enum class Method(
    val accuracy: Int
) {
    LEFT_RECTANGLES(1),
    RIGHT_RECTANGLES(1),
    MID_RECTANGLES(2),
    TRAPEZOID(2),
    SIMPSON(4),
}