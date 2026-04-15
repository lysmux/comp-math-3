import "@typespec/http";

using Http;

namespace IntegralSolver;

@error
model HttpError {
  status: string;
  message: string;
}

@error
model NotFoundError {
    @statusCode statusCode: 404;
    @body error: HttpError
}

@error
model CalculationImpossibleError {
    @statusCode statusCode: 400;
    @body error: HttpError
}

model Method {
    name: string
}
