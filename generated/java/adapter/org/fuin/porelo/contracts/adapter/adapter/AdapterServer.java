package org.fuin.porelo.contracts.adapter.adapter;

import java.io.IOException;
import org.fuin.porelo.contracts.http.Call;

/** What serves Adapter. */
public interface AdapterServer {
    /**
     * What the adapter is: its services, their functions and credential kinds, and the facts of its
     * forge.
     *
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    DescribeAnswer describe(Call<DescribeRequest> call) throws IOException;
}
