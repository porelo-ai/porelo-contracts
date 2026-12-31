package org.fuin.porelo.contracts.daemon.taskfiles;

import java.io.Serial;
import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.http.ContractException;
import org.fuin.porelo.contracts.http.ErrorKind;
import org.jspecify.annotations.Nullable;

/** Only a plain file is taken out; 'kind' says what stands there. */
public final class NotAPlainFile extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<NotAPlainFile> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String path = members_.required("path", Shapes.TEXT);
                        final String kind = members_.required("kind", Shapes.TEXT);
                        if (!members_.sound() || path == null || kind == null) {
                            return null;
                        }
                        return new NotAPlainFile(path, kind);
                    });
    private final transient String path;
    private final transient String kind;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param path The member path.
     * @param kind What stands at a path that is no plain file.
     */
    public NotAPlainFile(final String path, final String kind) {
        super("NotAPlainFile", ErrorKind.INVALID.status(), parameters_(path, kind));
        this.path = path;
        this.kind = kind;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final NotAPlainFile typed = Shapes.read(SHAPE, answered.parameters()).value();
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
     * Gives kind.
     *
     * @return What stands at a path that is no plain file.
     */
    public String kind() {
        return kind;
    }

    private static Map<String, @Nullable Object> parameters_(final String path, final String kind) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("path", path);
        document_.put("kind", kind);
        return document_;
    }
}
