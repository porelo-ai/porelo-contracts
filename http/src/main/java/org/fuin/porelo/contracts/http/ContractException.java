package org.fuin.porelo.contracts.http;

import java.io.Serial;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import org.jspecify.annotations.Nullable;

/**
 * An error a contract names. A handler throws it to answer it, a client throws it when it was
 * answered: as the generated type for an error the contract has, as this type for any other name.
 */
public class ContractException extends RuntimeException {

    @Serial private static final long serialVersionUID = 1L;

    private final String error;

    private final int status;

    private final transient Map<String, @Nullable Object> parameters;

    /**
     * Makes the exception.
     *
     * @param error The error's name in the contract.
     * @param status The HTTP status.
     * @param parameters The error's parameters as a document.
     */
    public ContractException(
            final String error, final int status, final Map<String, @Nullable Object> parameters) {
        // Neither the parameters nor their names: the sender chose both, and a log may keep this.
        super(error + " (" + status + ")");
        this.error = error;
        this.status = status;
        this.parameters = Collections.unmodifiableMap(new LinkedHashMap<>(parameters));
    }

    /**
     * Gives the error's name.
     *
     * @return The name, such as {@code NoSuchTask}.
     */
    public String error() {
        return error;
    }

    /**
     * Gives the status it travels with.
     *
     * @return The status.
     */
    public int status() {
        return status;
    }

    /**
     * Gives the parameters as they were sent.
     *
     * @return The parameters, unmodifiable.
     */
    public Map<String, @Nullable Object> parameters() {
        return parameters;
    }
}
