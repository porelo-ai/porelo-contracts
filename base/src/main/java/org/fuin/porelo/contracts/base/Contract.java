package org.fuin.porelo.contracts.base;

import java.util.List;

/**
 * A contract as its source names it. Every generated contract has one constant of this type.
 *
 * @param service The name a describe lists it under.
 * @param contract The contract's name, the first part of its routes.
 * @param major The major version; another one is another contract.
 * @param minor The minor version; a newer one only adds.
 * @param functions Its functions, in the contract's order.
 */
public record Contract(
        String service, String contract, int major, int minor, List<Function> functions) {

    /** Copies the functions. */
    public Contract {
        functions = List.copyOf(functions);
    }

    /**
     * Gives the version as it is written everywhere.
     *
     * @return {@code MAJOR.MINOR}.
     */
    public String version() {
        return major + "." + minor;
    }

    /**
     * Gives a function by its text.
     *
     * @param text The function's name in the contract.
     * @return The function.
     * @throws IllegalArgumentException If the contract has none of that name.
     */
    public Function function(final String text) {
        for (final Function function : functions) {
            if (function.name().equals(text)) {
                return function;
            }
        }
        throw new IllegalArgumentException(
                contract + " " + version() + " has no function '" + text + "'");
    }
}
