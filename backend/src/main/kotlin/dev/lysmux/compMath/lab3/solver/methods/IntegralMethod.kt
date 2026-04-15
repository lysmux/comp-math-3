package dev.lysmux.compMath.lab3.solver.methods

import dev.lysmux.compMath.lab3.domain.Method
import dev.lysmux.compMath.lab3.domain.UnaryFunction

interface IntegralMethod {
    val method: Method
    fun solve(
        function: UnaryFunction,
        interval: ClosedRange<Double>,
        partitions: Int
    ): Double
}