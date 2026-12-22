import "@typespec/openapi";
import "./git.tsp";

using TypeSpec.OpenAPI;

/**
 * What every describe holds, whether an adapter answers it over its socket or a program prints it: models more than
 * one contract uses.
 */
namespace Porelo.Common;

/**
 * One service: name is how Porelo and a credential name it ("review", "build"); contract is the contract's name
 * ("Review", "Build"), under which the service is served; version the contract's version the adapter was built for;
 * functions every function of the contract the adapter serves, mandatory and optional, as the contract spells them;
 * credentialKinds every kind of credential the service takes ("token", "ssh-key", "basic", "header", ...). Porelo
 * lends no credential of another kind to it.
 */
@friendlyName("Service")
@extension("x-porelo-common", true)
model Service {
    /** How Porelo and a credential name it: 1 to 64 letters, digits, dots, underscores and hyphens. */
    name: string;

    /** The contract's name, of the same characters. */
    contract: string;

    /** The contract's version, MAJOR.MINOR, as "2.0". */
    version: string;

    /** Every function the adapter serves of it, each once. */
    functions: string[];

    /** Every kind of credential the service takes, each once; empty when it takes none. */
    credentialKinds: string[];
}
