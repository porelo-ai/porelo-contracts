import "@typespec/http";
import "@typespec/openapi";
import "../common/describe.tsp";
import "../common/errors.tsp";

using TypeSpec.Http;
using TypeSpec.OpenAPI;

/**
 * What an adapter is: the services it offers, the functions of each it serves and the credential kinds each takes,
 * and where its instances host git. Asked first, on the adapter's socket and by its `describe` mode; Porelo then
 * calls only the services and functions named here. An adapter is refused by name, before any call, when a service
 * lacks a function its contract makes mandatory (AdapterLacksFunction), names a contract or major Porelo does not
 * speak (AdapterVersionUnknown), names Porelo's major at a higher minor than Porelo serves (AdapterTooNew), or names
 * a function its contract does not know at the minor it describes (AdapterFunctionUnknown). A service of the same
 * major at a minor at most Porelo's is accepted: an older adapter goes on working.
 */
@service(#{ title: "Adapter" })
@info(#{ version: "2.0" })
@extension("x-porelo-contract", #{ service: "adapter", contract: "Adapter", functions: #[] })
namespace Porelo.Adapter;

/** A web host and the API host that answers for it, both lower-case DNS names. */
model ApiAlias {
    web: string;
    api: string;
}

/**
 * Where a person revokes a token this adapter's forge issued: a phrase chosen by the client id's prefix, and one
 * for any other client id. At least one of the two is given.
 */
model RevocationHints {
    byClientPrefix?: Record<string>;
    default?: string;
}

/** A host of the forge beyond its git addresses (raw content, API) and the label Porelo shows for it. */
model KnownHost {
    host: string;
    label: string;
}

model DescribeRequest {}

/**
 * adapter is the adapter's name, as its executable is found; git is absent for an adapter whose instances host no
 * git. The forge facts are optional and static; an adapter leaving one out declares nothing for it.
 */
model DescribeAnswer {
    /** The adapter's name, as its executable is found. */
    adapter: string;

    services: Common.Service[];

    /** Absent for an adapter whose instances host no git. */
    git?: Common.Git;

    /**
     * Where a repository holds CI definitions; an entry ending in "/" is a directory from the repository's root, any
     * other entry a file name matched in every directory.
     */
    ciPaths?: string[];

    /** Web hosts whose API another host answers. */
    apiAliases?: ApiAlias[];

    /** Where a person revokes an authorized token. */
    revocationHints?: RevocationHints;

    /** The path below the forge's address where a person adds an SSH key ("user/settings/keys"). */
    keySettingsPage?: string;

    /** Hosts Porelo labels as this forge's in its egress report. */
    knownHosts?: KnownHost[];
}

/** What the adapter is: its services, their functions and credential kinds, and the facts of its forge. */
@post
@route("/Adapter/Describe")
op Describe(@body request: DescribeRequest):
    | DescribeAnswer
    | Common.InvalidParameter
    | Common.MethodNotFound
    | Common.Failed;
