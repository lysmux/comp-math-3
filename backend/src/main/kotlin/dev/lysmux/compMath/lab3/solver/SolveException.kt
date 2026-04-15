package dev.lysmux.compMath.lab3.solver

abstract class SolveException(
    val code: String,
    message: String
) : RuntimeException(message)

class MaximumDivisionException(iterations: Int)
    : SolveException(
        code = "maximumDivision",
        message = "Failed compute with provided tolerance"
    )

class IntegralDivergesException(message: String)
    : SolveException(
        code = "improperIntegralDiverges",
        message = message
    )

