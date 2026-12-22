package org.fuin.porelo.contracts.daemon.projects;

import java.io.Serial;
import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.http.ContractException;
import org.fuin.porelo.contracts.http.ErrorKind;
import org.jspecify.annotations.Nullable;

/** 'default' has no repository of that name; nothing was removed. */
public final class NoSuchDefaultRepository extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<NoSuchDefaultRepository> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String name = members_.required("name", Shapes.TEXT);
                        if (!members_.sound() || name == null) {
                            return null;
                        }
                        return new NoSuchDefaultRepository(name);
                    });
    private final transient String name;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param name The member name.
     */
    public NoSuchDefaultRepository(final String name) {
        super("NoSuchDefaultRepository", ErrorKind.UNKNOWN.status(), parameters_(name));
        this.name = name;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final NoSuchDefaultRepository typed = Shapes.read(SHAPE, answered.parameters()).value();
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

    private static Map<String, @Nullable Object> parameters_(final String name) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("name", name);
        return document_;
    }
}
