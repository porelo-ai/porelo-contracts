package org.fuin.porelo.contracts.http;

import java.util.Set;

/** One call of a contract; each contract's generated {@code Operation} implements it. */
public interface ContractOperation {

    /**
     * Gives the contract's name.
     *
     * @return The first part of the route.
     */
    String contract();

    /**
     * Gives the call's name.
     *
     * @return The second part of the route, as the contract writes it.
     */
    String call();

    /**
     * Gives the function the call belongs to.
     *
     * @return The function's text, empty when it belongs to none.
     */
    String function();

    /**
     * Tells whether the call can answer as a stream.
     *
     * @return Whether it can.
     */
    boolean streams();

    /**
     * Tells whether the call answers as a stream alone, so that a caller must ask for one.
     *
     * @return Whether it does.
     */
    default boolean streamsOnly() {
        return false;
    }

    /**
     * Gives the names of the request's members.
     *
     * @return The names, in the contract's order.
     */
    Set<String> members();

    /**
     * Gives the route.
     *
     * @return {@code /<contract>/<Method>}.
     */
    default String path() {
        return "/" + contract() + "/" + call();
    }
}
