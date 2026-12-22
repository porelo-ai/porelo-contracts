package org.fuin.porelo.contracts.http;

import java.io.IOException;
import org.fuin.porelo.contracts.base.WireRecord;

/** Runs a call; an answer a method returns arrives as one {@link Answers#last}. */
@FunctionalInterface
public interface Handler {

    /**
     * Runs the call.
     *
     * @param call The call.
     * @param answers Where its answers go.
     * @throws IOException If the caller is gone.
     */
    void handle(Call<? extends WireRecord> call, Answers<? super WireRecord> answers)
            throws IOException;
}
