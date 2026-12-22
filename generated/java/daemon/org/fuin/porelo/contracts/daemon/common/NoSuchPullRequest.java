package org.fuin.porelo.contracts.daemon.common;

import java.io.Serial;
import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.http.ContractException;
import org.fuin.porelo.contracts.http.ErrorKind;
import org.jspecify.annotations.Nullable;

/** A pull request address the forge does not know; nothing was made. */
public final class NoSuchPullRequest extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<NoSuchPullRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String url = members_.required("url", Shapes.TEXT);
                        if (!members_.sound() || url == null) {
                            return null;
                        }
                        return new NoSuchPullRequest(url);
                    });
    private final transient String url;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param url The member url.
     */
    public NoSuchPullRequest(final String url) {
        super("NoSuchPullRequest", ErrorKind.UNKNOWN.status(), parameters_(url));
        this.url = url;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final NoSuchPullRequest typed = Shapes.read(SHAPE, answered.parameters()).value();
        if (typed == null) {
            return answered;
        }
        typed.initCause(answered);
        return typed;
    }

    /**
     * Gives url.
     *
     * @return The member url.
     */
    public String url() {
        return url;
    }

    private static Map<String, @Nullable Object> parameters_(final String url) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("url", url);
        return document_;
    }
}
