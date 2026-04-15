import "@typespec/http";
import "@typespec/rest";
import "@typespec/openapi";

import "./models";
import "./interfaces";

@service(#{
    title: "Integral solver",
})
namespace IntegralSolver;