import "@typespec/http";
import "@typespec/openapi";

using TypeSpec.Http;
using TypeSpec.OpenAPI;

namespace Porelo.Common;

/** A model two contracts share. */
@extension("x-porelo-common", true)
@friendlyName("Shared")
model Shared {
    /** Its name. */
    name: string;
    /** What it holds, which is itself shared. */
    nested?: SharedNested;
}

@extension("x-porelo-common", true)
@friendlyName("SharedNested")
model SharedNested {
    count: int64;
}

/** Nothing has this name. */
@error
@extension("x-porelo-common", true)
@friendlyName("NotFound")
@extension("x-porelo-kind", "unknown")
model NotFound {
    @statusCode _: 404;
    error: "NotFound";
    parameters: {
        name: string;
    };
}
