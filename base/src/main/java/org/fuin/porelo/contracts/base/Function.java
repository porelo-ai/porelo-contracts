package org.fuin.porelo.contracts.base;

import java.util.List;

/**
 * One function of a contract.
 *
 * @param name Its text in the contract, as a describe names it.
 * @param mandatory Whether everyone who serves the contract must offer it.
 * @param since The minor that added it.
 * @param calls The calls that belong to it, by name.
 */
public record Function(String name, boolean mandatory, int since, List<String> calls) {

    /** Copies the calls. */
    public Function {
        calls = List.copyOf(calls);
    }
}
