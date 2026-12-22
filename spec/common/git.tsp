import "@typespec/openapi";

using TypeSpec.OpenAPI;

/** Where an adapter's instances host git. */
namespace Porelo.Common;

/**
 * The address forms under which the adapter's instances host git, each with scheme, host and port and ending in
 * "/", as "https://forge.example/" and "ssh://git\@forge.example/"; "<host>" stands for any instance's host.
 */
@friendlyName("Git")
@extension("x-porelo-common", true)
model Git {
    addresses: string[];
}
