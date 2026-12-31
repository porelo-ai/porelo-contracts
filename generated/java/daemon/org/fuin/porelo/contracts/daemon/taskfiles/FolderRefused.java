package org.fuin.porelo.contracts.daemon.taskfiles;

import java.io.Serial;
import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.http.ContractException;
import org.fuin.porelo.contracts.http.ErrorKind;
import org.jspecify.annotations.Nullable;

/** The folder is not read; 'reason' says why. */
public final class FolderRefused extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<FolderRefused> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String path = members_.required("path", Shapes.TEXT);
                        final String reason = members_.required("reason", Shapes.TEXT);
                        if (!members_.sound() || path == null || reason == null) {
                            return null;
                        }
                        return new FolderRefused(path, reason);
                    });
    private final transient String path;
    private final transient String reason;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param path The member path.
     * @param reason Why a folder is not read: it is not there, is no folder, the account cannot
     *     open it, or, for Checkout, git takes it for no repository of this account. One of
     *     `NOT_THERE`, `NO_FOLDER`, `NO_ACCESS`, `NO_CHECKOUT`.
     */
    public FolderRefused(final String path, final String reason) {
        super("FolderRefused", ErrorKind.REFUSED.status(), parameters_(path, reason));
        this.path = path;
        this.reason = reason;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final FolderRefused typed = Shapes.read(SHAPE, answered.parameters()).value();
        if (typed == null) {
            return answered;
        }
        typed.initCause(answered);
        return typed;
    }

    /**
     * Gives path.
     *
     * @return The member path.
     */
    public String path() {
        return path;
    }

    /**
     * Gives reason.
     *
     * @return Why a folder is not read: it is not there, is no folder, the account cannot open it,
     *     or, for Checkout, git takes it for no repository of this account. One of `NOT_THERE`,
     *     `NO_FOLDER`, `NO_ACCESS`, `NO_CHECKOUT`.
     */
    public String reason() {
        return reason;
    }

    private static Map<String, @Nullable Object> parameters_(
            final String path, final String reason) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("path", path);
        document_.put("reason", reason);
        return document_;
    }
}
