import "@typespec/http";
import "@typespec/openapi";

using TypeSpec.Http;
using TypeSpec.OpenAPI;

/** The errors every contract may answer, whatever is called. */
namespace Porelo.Common;

/**
 * A member of the request is wrong: 'parameter' names its place, such as identity.repositories[0], and never what was
 * sent.
 */
@friendlyName("InvalidParameter")
@extension("x-porelo-common", true)
@error
@extension("x-porelo-kind", "invalid")
model InvalidParameter {
    @statusCode _: 422;
    error: "InvalidParameter";
    parameters: {
        parameter: string;
    };
}

/**
 * A call that is not there, or one this socket does not offer: 'method' is the call as its path names it, such as
 * TaskControl/List.
 */
@friendlyName("MethodNotFound")
@extension("x-porelo-common", true)
@error
@extension("x-porelo-kind", "unknown")
model MethodNotFound {
    @statusCode _: 404;
    error: "MethodNotFound";
    parameters: {
        method: string;
    };
}

/** The method only works as a stream and was called without asking for one. */
@friendlyName("StreamRequired")
@extension("x-porelo-common", true)
@error
@extension("x-porelo-kind", "invalid")
model StreamRequired {
    @statusCode _: 422;
    error: "StreamRequired";
    parameters: {
        method: string;
    };
}

/** Anything else that went wrong. The message is for a person, not for a client to match on. */
@friendlyName("Failed")
@extension("x-porelo-common", true)
@error
@extension("x-porelo-kind", "failed")
model Failed {
    @statusCode _: 500;
    error: "Failed";
    parameters: {
        message: string;
    };
}
