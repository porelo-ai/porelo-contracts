package org.fuin.porelo.contracts.http;

import java.util.List;
import java.util.Set;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * One call as a handler and the guard see it. The request is read at its first use, so a guard can
 * refuse a caller before a malformed member is reported.
 *
 * @param <R> The request.
 */
public interface Call<R extends WireRecord> {

    /**
     * Gives who calls, as the server's source established it.
     *
     * @return The caller, never an unknown one.
     */
    Caller caller();

    /**
     * Gives the trace the request belongs to, as its sender said it. A trace a task sent is only
     * linked, never taken as the parent, since the task chose it; {@link #caller()} says who sent
     * it.
     *
     * @return The trace, or {@code null} when none was sent or its {@code traceparent} is malformed
     *     or there twice; a malformed {@code tracestate} alone is left out of it.
     */
    @Nullable TraceContext trace();

    /**
     * Gives the request.
     *
     * @return The request, read once.
     * @throws InvalidParameter With the first fault, if it is not what the contract says.
     */
    R request();

    /**
     * Gives the names of the members sent, those sent as {@code null} included.
     *
     * @return The names; works beside a malformed member.
     */
    Set<String> sent();

    /**
     * Gives a member that is a text, without reading the request.
     *
     * @param member The member's name.
     * @return Its text, or {@code null} when it was not sent or is no text.
     */
    @Nullable String text(String member);

    /**
     * Gives the members sent that the contract does not have.
     *
     * @return Their places at every depth, never a text the caller sent below a map.
     */
    List<String> unknown();

    /**
     * Passes on another request in place of the one sent.
     *
     * @param request The request the handler gets.
     * @return The call with it.
     */
    Call<R> with(R request);

    /**
     * Sees this call as one of a known request, for a guard that got it by its operation.
     *
     * @param <Q> The request.
     * @param type The request's class.
     * @return This call.
     * @throws ClassCastException If the operation's request is another one; from {@link #request()}
     *     when the request was not read yet.
     */
    <Q extends WireRecord> Call<Q> as(Class<Q> type);

    /**
     * Runs something once the answer was written, never when writing it failed.
     *
     * @param action What to run, on the handler's thread.
     */
    void afterAnswer(Runnable action);
}
