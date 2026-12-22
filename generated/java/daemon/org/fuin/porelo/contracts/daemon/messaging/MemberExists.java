package org.fuin.porelo.contracts.daemon.messaging;

import java.io.Serial;
import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.http.ContractException;
import org.fuin.porelo.contracts.http.ErrorKind;
import org.jspecify.annotations.Nullable;

/** The person has joined already. */
public final class MemberExists extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<MemberExists> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String person = members_.required("person", Shapes.TEXT);
                        final String user = members_.required("user", Shapes.TEXT);
                        if (!members_.sound() || person == null || user == null) {
                            return null;
                        }
                        return new MemberExists(person, user);
                    });
    private final transient String person;
    private final transient String user;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param person The member person.
     * @param user The member user.
     */
    public MemberExists(final String person, final String user) {
        super("MemberExists", ErrorKind.CONFLICT.status(), parameters_(person, user));
        this.person = person;
        this.user = user;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final MemberExists typed = Shapes.read(SHAPE, answered.parameters()).value();
        if (typed == null) {
            return answered;
        }
        typed.initCause(answered);
        return typed;
    }

    /**
     * Gives person.
     *
     * @return The member person.
     */
    public String person() {
        return person;
    }

    /**
     * Gives user.
     *
     * @return The member user.
     */
    public String user() {
        return user;
    }

    private static Map<String, @Nullable Object> parameters_(
            final String person, final String user) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("person", person);
        document_.put("user", user);
        return document_;
    }
}
