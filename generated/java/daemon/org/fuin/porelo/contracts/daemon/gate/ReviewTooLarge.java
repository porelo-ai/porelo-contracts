package org.fuin.porelo.contracts.daemon.gate;

import java.io.Serial;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.http.ContractException;
import org.fuin.porelo.contracts.http.ErrorKind;
import org.jspecify.annotations.Nullable;

/**
 * Review's file list, commits and log alone do not fit one message: nothing is sent rather than a
 * list a person would take for the whole. bytes is what that reply would take; command prints the
 * whole review on the daemon's machine.
 */
public final class ReviewTooLarge extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<ReviewTooLarge> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String name = members_.required("name", Shapes.TEXT);
                        final Long bytes = members_.required("bytes", Shapes.WHOLE);
                        final Long limit = members_.required("limit", Shapes.WHOLE);
                        final List<String> command =
                                members_.required("command", Shapes.list(Shapes.TEXT));
                        if (!members_.sound()
                                || name == null
                                || bytes == null
                                || limit == null
                                || command == null) {
                            return null;
                        }
                        return new ReviewTooLarge(name, bytes, limit, command);
                    });
    private final transient String name;
    private final transient long bytes;
    private final transient long limit;
    private final transient List<String> command;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param name The member name.
     * @param bytes The member bytes.
     * @param limit The member limit.
     * @param command The member command.
     */
    public ReviewTooLarge(
            final String name, final long bytes, final long limit, final List<String> command) {
        super(
                "ReviewTooLarge",
                ErrorKind.REFUSED.status(),
                parameters_(name, bytes, limit, command));
        this.name = name;
        this.bytes = bytes;
        this.limit = limit;
        this.command = command;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final ReviewTooLarge typed = Shapes.read(SHAPE, answered.parameters()).value();
        if (typed == null) {
            return answered;
        }
        typed.initCause(answered);
        return typed;
    }

    /**
     * Gives name.
     *
     * @return The member name.
     */
    public String name() {
        return name;
    }

    /**
     * Gives bytes.
     *
     * @return The member bytes.
     */
    public long bytes() {
        return bytes;
    }

    /**
     * Gives limit.
     *
     * @return The member limit.
     */
    public long limit() {
        return limit;
    }

    /**
     * Gives command.
     *
     * @return The member command.
     */
    public List<String> command() {
        return command;
    }

    private static Map<String, @Nullable Object> parameters_(
            final String name, final long bytes, final long limit, final List<String> command) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("name", name);
        document_.put("bytes", bytes);
        document_.put("limit", limit);
        document_.put("command", command);
        return document_;
    }
}
