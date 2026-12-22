package org.fuin.porelo.contracts.http;

import java.io.Serial;
import java.util.Map;

/**
 * A call that is not there. A guard that throws it gives, byte for byte, the answer of an unknown
 * or a cut path, and the connection stays.
 */
public final class MethodNotFound extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    /**
     * Makes the exception.
     *
     * @param method The call as its path names it, such as {@code TaskControl/List}.
     */
    public MethodNotFound(final String method) {
        super("MethodNotFound", ErrorKind.UNKNOWN.status(), Map.of("method", method));
    }

    /**
     * Makes the exception for a call the contract has.
     *
     * @param operation The call.
     * @return The exception.
     */
    public static MethodNotFound of(final ContractOperation operation) {
        return new MethodNotFound(operation.contract() + "/" + operation.call());
    }
}
