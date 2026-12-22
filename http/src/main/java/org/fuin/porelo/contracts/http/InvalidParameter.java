package org.fuin.porelo.contracts.http;

import java.io.Serial;
import java.util.Map;

/** A member of the request is wrong: named by its place, never by what was sent. */
public final class InvalidParameter extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    /**
     * Makes the exception; a handler may name any member its own rules refuse.
     *
     * @param parameter The member's place, such as {@code identity.repositories[0]}.
     */
    public InvalidParameter(final String parameter) {
        super("InvalidParameter", ErrorKind.INVALID.status(), Map.of("parameter", parameter));
    }

    /**
     * Gives the member's place.
     *
     * @return The place.
     */
    public String parameter() {
        return String.valueOf(parameters().get("parameter"));
    }
}
