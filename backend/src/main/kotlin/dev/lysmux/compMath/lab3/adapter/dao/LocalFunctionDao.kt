package dev.lysmux.compMath.lab3.adapter.dao

import dev.lysmux.compMath.lab3.domain.Function
import dev.lysmux.compMath.lab3.spi.FunctionDao
import ru.tinkoff.kora.common.Component
import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.sqrt

@Component
class LocalFunctionDao : FunctionDao {
    private val functions = listOf(
        Function(
            id = 1,
            view = "2x^3 - 9x^2 - 7x + 11",
            funcStr = "2*x^3 - 9*x^2 - 7*x + 11",
            func = { x -> 2 * x.pow(3) - 9 * x.pow(2) - 7 * x + 11 }
        ),
        Function(
            id = 2,
            view = "1/x",
            funcStr = "1/x",
            func = { x -> 1 / x }
        ),
        Function(
            id = 3,
            view = "1/sqrt(|x|)",
            funcStr = "1/sqrt(|x|)",
            func = { x -> 1 / sqrt(abs(x)) }
        )
    )

    override fun get(id: Int): Function? {
        return functions.find { it.id == id }
    }

    override fun getAll(): List<Function> {
        return functions
    }
}