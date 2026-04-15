package dev.lysmux.compMath.lab3.solver.methods

import dev.lysmux.compMath.lab3.domain.Method
import dev.lysmux.compMath.lab3.domain.UnaryFunction
import ru.tinkoff.kora.common.Component
import java.math.BigDecimal

@Component
class IntegralSimpsonMethod : IntegralMethod {
    override val method = Method.SIMPSON

    override fun solve(
        function: UnaryFunction,
        interval: ClosedRange<Double>,
        partitions: Int
    ): Double {
        require(partitions %  2 == 0) { "Partitions must be even" }

        val h = (interval.endInclusive - interval.start) / partitions
        var sum = function(interval.start) + function(interval.endInclusive)

        for (i in 1 until partitions) {
            val x = interval.start + i * h
            val k = if (i % 2 == 0) 2 else 4
            sum += function(x) * k
        }

        return sum * h / 3
    }
}

