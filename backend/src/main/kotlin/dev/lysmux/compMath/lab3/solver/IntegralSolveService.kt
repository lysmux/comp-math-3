package dev.lysmux.compMath.lab3.solver

import dev.lysmux.compMath.lab3.domain.Function
import dev.lysmux.compMath.lab3.domain.IntegralSolution
import dev.lysmux.compMath.lab3.domain.Method
import dev.lysmux.compMath.lab3.domain.UnaryFunction
import dev.lysmux.compMath.lab3.shared.interceptors.EntityNotFoundException
import dev.lysmux.compMath.lab3.solver.methods.IntegralMethod
import ru.tinkoff.kora.application.graph.All
import ru.tinkoff.kora.common.Component
import ru.tinkoff.kora.common.Tag
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin

private const val MAX_N = 268435456
private const val START_N = 4
private const val BREAKPOINT_THRESHOLD = 0.001

private const val DELTA = 0.0001

@Component
class EquationSolveService(
    @Tag(Tag.Any::class) private val solvers: All<IntegralMethod>
) {
    val methods
        get() = solvers.map { it.method }

    fun solve(
        method: Method,
        function: Function,
        interval: ClosedRange<Double>,
        eps: Double
    ): IntegralSolution {
        val solver = solvers.find { it.method == method }
            ?: throw EntityNotFoundException("Solver $method not found")

        require(interval.start < interval.endInclusive) { "Interval start must be less than end" }
        require(eps > 0) { "Epsilon must be positive" }

        val breakpoints = findBreakpoints(function.func, interval)
        val intervals = interval.split(breakpoints)

        breakpoints.forEach { pt ->
            val (a, b) = when (pt) {
                interval.start -> pt + DELTA to pt + 2 * DELTA
                interval.endInclusive -> pt - 2 * DELTA to pt - DELTA
                else -> 0.0 to 0.0
            }

            if (calcArea(function.func, a, b) > BREAKPOINT_THRESHOLD) {
                throw IntegralDivergesException("Integral diverges at $pt")
            }
        }

        var integral1: Double
        var integral2: Double
        var n = START_N

        while (true) {
            integral1 = solver.solveByIntervals(
                function = function.func,
                intervals = intervals,
                partitions = n
            )

            n *= 2
            if (n > MAX_N) throw MaximumDivisionException(MAX_N)

            integral2 = solver.solveByIntervals(
                function = function.func,
                intervals = intervals,
                partitions = n
            )

            if (calcRunge(method, integral1, integral2) < eps) {
                return IntegralSolution(integral2, n)
            }
        }
    }

    private fun calcRunge(method: Method, integral1: Double, integral2: Double): Double {
        return abs(integral2 - integral1) / (2.0.pow(method.accuracy) - 1)
    }
    private fun calcArea(function: UnaryFunction, a: Double, b: Double): Double {
        val width = abs(b - a)
        val mid = (a + b) / 2
        return try {
            val fMid = abs(function(mid))
            fMid * width
        } catch (_: Exception) {
            Double.MAX_VALUE
        }
    }
}

fun ClosedRange<Double>.split(points: List<Double>): List<ClosedRange<Double>> {
    val singularityCoords = points.toSet()

    return (points + start + endInclusive)
        .distinct()
        .sorted()
        .zipWithNext { a, b ->
            val s = if (a in singularityCoords) a + DELTA else a
            val e = if (b in singularityCoords) b - DELTA else b
            s..e
        }
        .filter { it.start < it.endInclusive }
}

fun IntegralMethod.solveByIntervals(
    function: UnaryFunction,
    intervals: List<ClosedRange<Double>>,
    partitions: Int
): Double {
    return intervals.sumOf {
        solve(function, it, partitions)
    }
}

private const val SAMPLES = 20_000
private const val HUGE_VALUE_THRESHOLD = 1e6
private const val ABRUPT_JUMP_SCALE = 80.0
private const val CLUSTER_TOLERANCE_MIN = 1e-7
private const val BOUNDARY_REFINEMENT_ITERATIONS = 70

fun findBreakpoints(func: (Double) -> Double, interval: ClosedRange<Double>): List<Double> {
    val start = interval.start
    val end = interval.endInclusive

    if (!start.isFinite() || !end.isFinite() || start >= end) return emptyList()

    val step = (end - start) / SAMPLES
    if (step == 0.0) return emptyList()

    val rawCandidates = mutableListOf<Double>()

    var prevX = start
    var prev = safeEval(func, prevX)

    for (i in 1..SAMPLES) {
        val x = start + i * step
        val curr = safeEval(func, x)

        if ((prev == null) xor (curr == null)) {
            rawCandidates += refineBoundary(func, prevX, x)
        } else if (prev != null && curr != null) {
            val scale = max(1.0, max(abs(prev), abs(curr)))

            val hugeOpposite = abs(prev) > HUGE_VALUE_THRESHOLD && abs(curr) > HUGE_VALUE_THRESHOLD && prev * curr < 0.0

            val abruptJump = abs(curr - prev) > ABRUPT_JUMP_SCALE * scale

            if (hugeOpposite || abruptJump) {
                rawCandidates += (prevX + x) / 2.0
            }
        }

        prevX = x
        prev = curr
    }

    return clusterPoints(rawCandidates, tolerance = max(step * 2.0, CLUSTER_TOLERANCE_MIN))
}

private fun safeEval(func: (Double) -> Double, x: Double): Double? {
    val value = runCatching { func(x) }.getOrNull() ?: return null
    return if (value.isFinite()) value else null
}

private fun refineBoundary(func: (Double) -> Double, left: Double, right: Double): Double {
    var l = min(left, right)
    var r = max(left, right)

    var lDefined = safeEval(func, l) != null
    val rDefined = safeEval(func, r) != null

    if (lDefined == rDefined) return (l + r) / 2.0

    repeat(BOUNDARY_REFINEMENT_ITERATIONS) {
        val mid = (l + r) / 2.0
        val midDefined = safeEval(func, mid) != null

        if (midDefined == lDefined) {
            l = mid
            lDefined = midDefined
        } else {
            r = mid
        }
    }

    return (l + r) / 2.0
}

private fun clusterPoints(points: List<Double>, tolerance: Double): List<Double> {
    if (points.isEmpty()) return emptyList()

    val sorted = points.sorted()
    val result = mutableListOf<Double>()

    var sum = sorted.first()
    var count = 1

    for (i in 1 until sorted.size) {
        val prev = sorted[i - 1]
        val curr = sorted[i]

        if (abs(curr - prev) <= tolerance) {
            sum += curr
            count++
        } else {
            result += sum / count
            sum = curr
            count = 1
        }
    }

    result += sum / count
    return result
}