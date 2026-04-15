import "@typespec/http";
import "@typespec/openapi";
import "../models/main.tsp";

using Http;
using OpenAPI;

namespace IntegralSolver;

@route("integrals")
@tag("Integral")
interface IntegralController {
    @get
    @route("/methods")
    @operationId("listMethods")
    listMethods(): Method[];

    @get
    @route("")
    @operationId("listFunctions")
    list(): Function[];

    @get
    @route("/{id}")
    @operationId("getFunction")
    get(@minValue(1)  @path id: int32): Function | NotFoundError;

    @post
    @route("/{id}/solve")
    @operationId("solveIntegral")
    solve(
        @minValue(1)  @path id: int32,
        @body request: IntegralSolveRequest
        ): IntegralSolution | NotFoundError | CalculationImpossibleError;
}