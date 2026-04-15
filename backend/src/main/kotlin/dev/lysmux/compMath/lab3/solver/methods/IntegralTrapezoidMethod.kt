package dev.lysmux.compMath.lab3.solver.methods

import dev.lysmux.compMath.lab3.domain.Method
import dev.lysmux.compMath.lab3.domain.UnaryFunction
import ru.tinkoff.kora.common.Component

@Component
class IntegralTrapezoidMethod : IntegralMethod {
    override val method = Method.TRAPEZOID

    override fun solve(
        function: UnaryFunction,
        interval: ClosedRange<Double>,
        partitions: Int
    ): Double {
        val h = (interval.endInclusive - interval.start) / partitions
        var sum = function(interval.start) + function(interval.endInclusive)

        for (i in 1 until partitions) {
            sum += 2 * function(interval.start + i * h)
        }

        return sum * h / 2
    }
}

