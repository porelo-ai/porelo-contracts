package org.fuin.porelo.contracts.http.standin;

import java.io.IOException;

/** What a test has the stand-in do with one request. */
@FunctionalInterface
public interface Script {

    /**
     * Answers the request, on the connection's thread. A script that returns without an answer, or
     * throws, is answered as {@code Failed} with status 500.
     *
     * @param received The request, whole.
     * @param answering Takes what is answered.
     * @throws IOException If the caller is gone.
     */
    void answer(Received received, Answering answering) throws IOException;
}
