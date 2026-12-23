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
@info(#{ version: "2.1" })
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

    /**
     * The path below the forge's address where an account's public keys are read, "<login>.keys" with <login> for the
     * account's login. Not keySettingsPage, where a person adds a key. A relative path without a leading "/", a scheme,
     * a host or white space, any other refused by the caller. Absent where the forge has none, or the adapter does not
     * say.
     */
    accountKeysPage?: string;

    /**
     * The path below the forge's address where a repository's deploy keys are kept, "<owner>/<repository>/settings/keys"
     * with <owner> and <repository> for the repository's. A path of the form accountKeysPage has. Absent where the forge
     * has none, or the adapter does not say.
     */
    deployKeysPage?: string;

    /**
     * The ref a pull request's head is fetched by from the repository it goes into, "refs/pull/<number>/head" with
     * <number> for the pull request's. One full ref below "refs/" as git takes it, never a refspec: no ":", "+" or "*",
     * any other refused by the caller. Absent where the forge has none, or the adapter does not say.
     */
    pullRequestRef?: string;

    /**
     * The user name git sends with a token whose credential states none: 1 to 256 printable ASCII characters without a
     * space or ":", any other refused by the caller. Absent where the adapter does not say; the caller then has none to
     * send.
     */
    gitUserName?: string;

    /**
     * The name of the forge's product to show to a person, such as "GitHub": one line of 1 to 64 characters without a
     * control character. It says nothing about which hosts are of it. Absent where the adapter names none; the adapter's
     * own name is then what can be shown.
     */
    displayName?: string;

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
