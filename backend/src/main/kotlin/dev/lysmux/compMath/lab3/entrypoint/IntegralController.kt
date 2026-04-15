package dev.lysmux.compMath.lab3.entrypoint

import dev.lysmux.compMath.lab3.domain.Method
import dev.lysmux.compMath.lab3.openapi.api.IntegralApiDelegate
import dev.lysmux.compMath.lab3.openapi.api.IntegralApiResponses
import dev.lysmux.compMath.lab3.openapi.model.Function
import dev.lysmux.compMath.lab3.openapi.model.IntegralSolution
import dev.lysmux.compMath.lab3.openapi.model.IntegralSolveRequest
import dev.lysmux.compMath.lab3.shared.interceptors.EntityNotFoundException
import dev.lysmux.compMath.lab3.solver.EquationSolveService
import dev.lysmux.compMath.lab3.spi.FunctionDao
import ru.tinkoff.kora.common.Component


@Component
class IntegralController(
    private val functionDao: FunctionDao,
    private val solveService: EquationSolveService
) : IntegralApiDelegate {
    override fun listMethods(): IntegralApiResponses.ListMethodsApiResponse {
        return IntegralApiResponses.ListMethodsApiResponse(
            content = solveService.methods.map {
                dev.lysmux.compMath.lab3.openapi.model.Method(
                    name = it.name
                )
            }
        )
    }

    override fun listFunctions(): IntegralApiResponses.ListFunctionsApiResponse {
        return IntegralApiResponses.ListFunctionsApiResponse(
            content = functionDao.getAll().map {
                Function(
                    id = it.id,
                    view = it.view,
                    func = it.funcStr
                )
            }
        )
    }

    override fun getFunction(id: Int): IntegralApiResponses.GetFunctionApiResponse {
        val function = functionDao.get(id)
            ?: throw EntityNotFoundException("Function with id $id not found")

        return IntegralApiResponses.GetFunctionApiResponse.GetFunction200ApiResponse(
            content = Function(
                id = function.id,
                view = function.view,
                func = function.funcStr
            )
        )
    }

    override fun solveIntegral(
        id: Int,
        integralSolveRequest: IntegralSolveRequest
    ): IntegralApiResponses.SolveIntegralApiResponse {
        val function = functionDao.get(id)
            ?: throw EntityNotFoundException("Function with id $id not found")

        val method = try {
            Method.valueOf(integralSolveRequest.method.uppercase())
        } catch (_: IllegalArgumentException) {
            throw EntityNotFoundException("Method ${integralSolveRequest.method} not found. Possible values: ${Method.entries.joinToString { it.name }}")
        }

        val solution = solveService.solve(
            method = method,
            function = function,
            interval = integralSolveRequest.a..integralSolveRequest.b,
            eps = integralSolveRequest.eps
        )

        return IntegralApiResponses.SolveIntegralApiResponse.SolveIntegral200ApiResponse(
            content = IntegralSolution(
                result = solution.result,
                partitions = solution.partitions
            )
        )
    }
}