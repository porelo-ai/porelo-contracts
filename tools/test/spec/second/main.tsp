import "@typespec/http";
import "@typespec/openapi";
import "../common/main.tsp";

using TypeSpec.Http;
using TypeSpec.OpenAPI;

@service(#{ title: "Second" })
@info(#{ version: "2.0.0" })
@extension("x-porelo-contract", #{ service: "sample", contract: "Second", functions: #[] })
namespace Porelo.Second;

model GetRequest {}

model GetAnswer {
    shared: Porelo.Common.Shared;
}

@post
@route("/Second/Get")
op Get(@body request: GetRequest): GetAnswer | Porelo.Common.NotFound;
