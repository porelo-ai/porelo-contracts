package org.fuin.porelo.contracts.daemon.taskcontrol;

import java.io.Serial;
import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.http.ContractException;
import org.fuin.porelo.contracts.http.ErrorKind;
import org.jspecify.annotations.Nullable;

/**
 * A Start or CanStart broke one of the rules Porelo keeps itself, refused before anything is made.
 * 'rule' is foreignWorkLeadsOut (another task's work with project services, push, added credentials
 * or a clearance of allow or off), foreignWorkNamesNoRights (another task's work and no rights
 * named), rejectWithPush, rejectOverOwnWork, pushWithoutOwnWork, or exceedsParent (a start through
 * a task's endpoint asking more than the starting task holds); 'detail' names the part that breaks
 * it.
 */
public final class StartRuleBroken extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<StartRuleBroken> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String rule = members_.required("rule", Shapes.TEXT);
                        final String detail = members_.required("detail", Shapes.TEXT);
                        if (!members_.sound() || rule == null || detail == null) {
                            return null;
                        }
                        return new StartRuleBroken(rule, detail);
                    });
    private final transient String rule;
    private final transient String detail;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param rule The member rule.
     * @param detail The member detail.
     */
    public StartRuleBroken(final String rule, final String detail) {
        super("StartRuleBroken", ErrorKind.REFUSED.status(), parameters_(rule, detail));
        this.rule = rule;
        this.detail = detail;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final StartRuleBroken typed = Shapes.read(SHAPE, answered.parameters()).value();
        if (typed == null) {
            return answered;
        }
        typed.initCause(answered);
        return typed;
    }

    /**
     * Gives rule.
     *
     * @return The member rule.
     */
    public String rule() {
        return rule;
    }

    /**
     * Gives detail.
     *
     * @return The member detail.
     */
    public String detail() {
        return detail;
    }

    private static Map<String, @Nullable Object> parameters_(
            final String rule, final String detail) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("rule", rule);
        document_.put("detail", detail);
        return document_;
    }
}
