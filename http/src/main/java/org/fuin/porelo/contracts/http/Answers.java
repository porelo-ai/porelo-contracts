package org.fuin.porelo.contracts.http;

import java.io.IOException;
import org.fuin.porelo.contracts.base.WireRecord;

/**
 * Where a call that can stream writes its answers.
 *
 * @param <A> The answer.
 */
public interface Answers<A extends WireRecord> {

    /**
     * Tells what the caller asked for.
     *
     * @return {@code true} for a stream, {@code false} for one answer.
     */
    boolean streaming();

    /**
     * Sends an answer others follow. An empty page keeps a waiting caller told.
     *
     * @param answer The answer.
     * @throws IOException If the caller is gone.
     */
    void more(A answer) throws IOException;

    /**
     * Sends the last answer.
     *
     * @param answer The answer.
     * @throws IOException If the caller is gone.
     */
    void last(A answer) throws IOException;

    /**
     * Tells whether the caller is still there, without waiting; the first time it is asked, it is.
     *
     * @return Whether it is.
     */
    boolean open();
}
