package org.fuin.porelo.contracts.http;

/**
 * Stands around every call of a contract an {@link HttpClient} makes, streams included, so that a
 * program can trace them without code at each call. A plain request is sent exactly as given, and
 * the tracer is not asked.
 */
@FunctionalInterface
public interface ClientTracer {

    /**
     * Begins a call. It is asked once for each call, on the caller's thread and before the wait for
     * the connection; the time it takes counts against the call's limits. What it throws reaches
     * the caller, and the call is not made.
     *
     * @param operation Which call.
     * @return The call as the tracer sees it.
     */
    ClientCall begin(ContractOperation operation);
}
