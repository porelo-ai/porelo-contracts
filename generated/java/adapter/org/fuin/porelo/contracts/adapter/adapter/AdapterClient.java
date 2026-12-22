package org.fuin.porelo.contracts.adapter.adapter;

import org.fuin.porelo.contracts.http.CallFailedException;
import org.fuin.porelo.contracts.http.ContractException;
import org.fuin.porelo.contracts.http.HttpClient;
import org.fuin.porelo.contracts.http.Limits;

/**
 * Calls Adapter.
 *
 * @param http The connection; other contracts' clients may stand on it too.
 */
public record AdapterClient(HttpClient http) {

    /**
     * What the adapter is: its services, their functions and credential kinds, and the facts of its
     * forge.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public DescribeAnswer describe(final DescribeRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.DESCRIBE, request, DescribeAnswer::read, limits).value();
        } catch (final ContractException ex) {
            throw AdapterErrors.typed(ex);
        }
    }
}
