package dev.lysmux.compMath.lab3.spi

import dev.lysmux.compMath.lab3.domain.Function

interface FunctionDao {
    fun get(id: Int): Function?

    fun getAll(): List<Function>
}