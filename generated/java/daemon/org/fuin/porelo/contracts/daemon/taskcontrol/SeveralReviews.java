package org.fuin.porelo.contracts.daemon.taskcontrol;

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
 * Several tasks of the checkout review the pull request; nothing was started. All but one have to
 * be removed first.
 */
public final class SeveralReviews extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<SeveralReviews> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String url = members_.required("url", Shapes.TEXT);
                        final List<String> tasks =
                                members_.required("tasks", Shapes.list(Shapes.TEXT));
                        final String detail = members_.required("detail", Shapes.TEXT);
                        if (!members_.sound() || url == null || tasks == null || detail == null) {
                            return null;
                        }
                        return new SeveralReviews(url, tasks, detail);
                    });
    private final transient String url;
    private final transient List<String> tasks;
    private final transient String detail;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param url The pull request's address.
     * @param tasks The tasks' names.
     * @param detail For a person.
     */
    public SeveralReviews(final String url, final List<String> tasks, final String detail) {
        super("SeveralReviews", ErrorKind.CONFLICT.status(), parameters_(url, tasks, detail));
        this.url = url;
        this.tasks = tasks;
        this.detail = detail;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final SeveralReviews typed = Shapes.read(SHAPE, answered.parameters()).value();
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
     * Gives tasks.
     *
     * @return The tasks' names.
     */
    public List<String> tasks() {
        return tasks;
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
            final String url, final List<String> tasks, final String detail) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("url", url);
        document_.put("tasks", tasks);
        document_.put("detail", detail);
        return document_;
    }
}
