package org.fuin.porelo.contracts.http;

import java.io.IOException;
import org.fuin.porelo.contracts.base.WireRecord;

/**
 * Stands around every call of a contract, on the handler's thread: it refuses by throwing, passes
 * on another request, or wraps the answers.
 *
 * @param <O> The contract's operations.
 */
@FunctionalInterface
public interface Guard<O extends Enum<O> & ContractOperation> {

    /**
     * Guards a call.
     *
     * @param operation Which call it is.
     * @param call The call, not read yet.
     * @param answers Where its answers go.
     * @param handler What runs it.
     * @throws IOException If the caller is gone.
     */
    void around(
            O operation,
            Call<? extends WireRecord> call,
            Answers<? super WireRecord> answers,
            Handler handler)
            throws IOException;

    /**
     * Gives the guard that lets every call through.
     *
     * @param <O> The contract's operations.
     * @return The guard.
     */
    static <O extends Enum<O> & ContractOperation> Guard<O> none() {
        return (operation, call, answers, handler) -> handler.handle(call, answers);
    }
}
