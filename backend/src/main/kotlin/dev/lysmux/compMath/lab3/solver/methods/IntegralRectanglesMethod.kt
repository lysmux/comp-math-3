package dev.lysmux.compMath.lab3.solver.methods

import dev.lysmux.compMath.lab3.domain.Method
import dev.lysmux.compMath.lab3.domain.UnaryFunction
import ru.tinkoff.kora.common.Component

abstract class IntegralRectanglesMethod : IntegralMethod {
    abstract val offset: Double
    override fun solve(
        function: UnaryFunction,
        interval: ClosedRange<Double>,
        partitions: Int
    ): Double {
        val h = (interval.endInclusive - interval.start) / partitions
        val startX = interval.start + h * offset
        var result = 0.0

        repeat(partitions) {
            val x = startX + it * h
            result += function(x)
        }

        return result * h
    }
}

@Component
class IntegralLeftRectanglesMethod : IntegralRectanglesMethod() {
    override val method = Method.LEFT_RECTANGLES
    override val offset = 0.0
}

@Component
class IntegralRightRectanglesMethod : IntegralRectanglesMethod() {
    override val method = Method.RIGHT_RECTANGLES
    override val offset = 1.0
}

@Component
class IntegralMidRectanglesMethod : IntegralRectanglesMethod() {
    override val method = Method.MID_RECTANGLES
    override val offset = 0.5
}

