package dev.lysmux.compMath.lab3.domain

typealias UnaryFunction = (Double) -> Double


data class Function(
    val id: Int,
    val view: String,
    val funcStr: String,
    val func: UnaryFunction
)
