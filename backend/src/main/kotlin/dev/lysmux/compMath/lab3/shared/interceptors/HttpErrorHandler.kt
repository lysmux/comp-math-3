package dev.lysmux.compMath.lab3.shared.interceptors

import dev.lysmux.compMath.lab3.openapi.model.HttpError
import dev.lysmux.compMath.lab3.solver.SolveException
import ru.tinkoff.kora.common.Component
import ru.tinkoff.kora.http.common.body.HttpBody
import ru.tinkoff.kora.http.server.common.HttpServerResponse
import ru.tinkoff.kora.json.common.JsonWriter

@Component
class HttpErrorHandler(
    private val errorWriter: JsonWriter<HttpError>
) {
    fun handle(ex: Throwable): HttpServerResponse {
        return when (ex) {
            is ValidationException -> handleValidationException(ex)
            is EntityNotFoundException -> handleEntityNotFoundException(ex)
            is SolveException -> handleSolveException(ex)
            else -> handleDefaultException(ex)
        }
    }
    fun handleSolveException(ex: SolveException) = response(400, ex.message ?: "Could not solve")

    fun handleValidationException(ex: ValidationException) = response(400, ex.message ?: "Bad Request")

    fun handleEntityNotFoundException(ex: EntityNotFoundException) = response(404, ex.message ?: "Not Found")

    fun handleDefaultException(ex: Throwable) = response(500, ex.message ?: "Internal Server Error")

    fun response(code: Int, body: String): HttpServerResponse {
        val error = HttpError(
            status = "Error",
            message = body
        )
        val errorBody = HttpBody.json(errorWriter.toString(error))

        return HttpServerResponse.of(code, errorBody)
    }
}