package org.fuin.porelo.contracts.http.standin;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import org.fuin.porelo.contracts.http.HttpClient.Header;
import org.jspecify.annotations.Nullable;

/**
 * Takes what one request is answered: one whole answer, a stream of events, nothing, or a part and
 * then the end of the connection. Each method writes at once.
 */
public interface Answering {

    /**
     * Answers 200 with a document.
     *
     * @param document The document, such as a record's {@code toDocument()}.
     * @throws IOException If the caller is gone.
     */
    void document(Map<String, ? extends @Nullable Object> document) throws IOException;

    /**
     * Answers an error of the contract: with its status as a plain answer, or as the event {@code
     * error} once a stream has begun, which it ends.
     *
     * @param name The error's name.
     * @param status Its HTTP status; not sent once a stream has begun.
     * @param parameters Its parameters.
     * @throws IOException If the caller is gone.
     */
    void error(String name, int status, Map<String, ? extends @Nullable Object> parameters)
            throws IOException;

    /**
     * Answers any status with bytes as they are.
     *
     * <p>With a header {@code Transfer-Encoding: chunked} the body is taken as framed already, and
     * no length is added. With a {@code Content-Length} of its own that is larger than the body,
     * followed by {@link #nothing}, the answer stays unfinished and the connection open; a script
     * that returns without it breaks off there.
     *
     * @param status The status.
     * @param headers The headers; {@code Content-Length} is added unless one of them says how long
     *     the body is. With {@code Connection: close} the connection ends after the answer.
     * @param body The body.
     * @throws IOException If the caller is gone.
     */
    void raw(int status, List<Header> headers, byte[] body) throws IOException;

    /**
     * Sends the event {@code more}; the first event begins the stream.
     *
     * @param document Its document.
     * @throws IOException If the caller is gone.
     */
    void more(Map<String, ? extends @Nullable Object> document) throws IOException;

    /**
     * Sends the event {@code last} and ends the stream.
     *
     * @param document Its document.
     * @throws IOException If the caller is gone.
     */
    void last(Map<String, ? extends @Nullable Object> document) throws IOException;

    /**
     * Sends an event of any name with any data and leaves the stream open; a script that returns
     * then ends the stream with no {@code last}, as a server does whose streams have none.
     *
     * @param name The event's name.
     * @param data Its data; each line is sent as one of its own.
     * @throws IOException If the caller is gone.
     */
    void event(String name, String data) throws IOException;

    /**
     * Sends nothing further and waits until the caller closes the connection, or the stand-in does;
     * then it returns. Before an answer it leaves the call unanswered; after {@link #more} or
     * {@link #event} it leaves the stream quiet, so a test sees that a cancel closed it.
     */
    void nothing();

    /** Closes the connection now: before an answer when none was begun, else between two events. */
    void breakOff();

    /**
     * Begins an answer with its whole length and closes the connection in the middle of its body.
     *
     * @param status The status.
     * @param headers The headers, without a length.
     * @param body The whole body.
     * @param sent How many bytes of the body are sent.
     * @throws IOException If the caller is gone.
     */
    void breakOffInAnswer(int status, List<Header> headers, byte[] body, int sent)
            throws IOException;

    /**
     * Begins an event and closes the connection in the middle of its data.
     *
     * @param name The event's name.
     * @param data Its whole data.
     * @param sent How many characters of the data are sent.
     * @throws IOException If the caller is gone.
     */
    void breakOffInEvent(String name, String data, int sent) throws IOException;
}
