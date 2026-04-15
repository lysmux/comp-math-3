import "@typespec/http";
import "@typespec/openapi";

using Http;
using OpenAPI;

namespace IntegralSolver;

model IntegralSolveRequest {
    a: float64,
    b: float64,
    eps: float64,
    method: string
}

model Function {
    id : int32;
    func: string,
    view: string
}

model IntegralSolution {
    result: float64,
    partitions: int32
}