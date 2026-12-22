package org.fuin.porelo.contracts.daemon.gate;

import java.io.Serial;
import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.http.ContractException;
import org.fuin.porelo.contracts.http.ErrorKind;
import org.jspecify.annotations.Nullable;

/**
 * Reject was given the commit the person reviewed, and the push under name is no longer that
 * commit: nothing was discarded, recorded or told. now is what waits, for its own review; absent
 * when nothing waits.
 */
public final class NewerPushWaits extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<NewerPushWaits> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String name = members_.required("name", Shapes.TEXT);
                        final String reviewed = members_.required("reviewed", Shapes.TEXT);
                        final String now = members_.optional("now", Shapes.TEXT);
                        if (!members_.sound() || name == null || reviewed == null) {
                            return null;
                        }
                        return new NewerPushWaits(name, reviewed, now);
                    });
    private final transient String name;
    private final transient String reviewed;
    private final transient @Nullable String now;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param name The member name.
     * @param reviewed The member reviewed.
     * @param now The member now.
     */
    public NewerPushWaits(final String name, final String reviewed, final @Nullable String now) {
        super("NewerPushWaits", ErrorKind.CONFLICT.status(), parameters_(name, reviewed, now));
        this.name = name;
        this.reviewed = reviewed;
        this.now = now;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final NewerPushWaits typed = Shapes.read(SHAPE, answered.parameters()).value();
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
     * Gives reviewed.
     *
     * @return The member reviewed.
     */
    public String reviewed() {
        return reviewed;
    }

    /**
     * Gives now.
     *
     * @return The member now.
     */
    public @Nullable String now() {
        return now;
    }

    private static Map<String, @Nullable Object> parameters_(
            final String name, final String reviewed, final @Nullable String now) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("name", name);
        document_.put("reviewed", reviewed);
        if (now != null) {
            document_.put("now", now);
        }
        return document_;
    }
}
