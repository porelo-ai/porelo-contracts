package org.fuin.porelo.contracts.daemon.taskcontrol;

import java.io.Serial;
import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.http.ContractException;
import org.fuin.porelo.contracts.http.ErrorKind;
import org.jspecify.annotations.Nullable;

/** The pull request is merged or closed; nothing was made. */
public final class PullRequestEnded extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<PullRequestEnded> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String url = members_.required("url", Shapes.TEXT);
                        final String detail = members_.required("detail", Shapes.TEXT);
                        if (!members_.sound() || url == null || detail == null) {
                            return null;
                        }
                        return new PullRequestEnded(url, detail);
                    });
    private final transient String url;
    private final transient String detail;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param url The pull request's address.
     * @param detail For a person.
     */
    public PullRequestEnded(final String url, final String detail) {
        super("PullRequestEnded", ErrorKind.CONFLICT.status(), parameters_(url, detail));
        this.url = url;
        this.detail = detail;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final PullRequestEnded typed = Shapes.read(SHAPE, answered.parameters()).value();
        if (typed == null) {
            return answered;
        }
        typed.initCause(answered);
        return typed;
    }

    /**
     * Gives url.
     *
     * @return The pull request's address.
     */
    public String url() {
        return url;
    }

    /**
     * Gives detail.
     *
     * @return For a person.
     */
    public String detail() {
        return detail;
    }

    private static Map<String, @Nullable Object> parameters_(
            final String url, final String detail) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("url", url);
        document_.put("detail", detail);
        return document_;
    }
}
