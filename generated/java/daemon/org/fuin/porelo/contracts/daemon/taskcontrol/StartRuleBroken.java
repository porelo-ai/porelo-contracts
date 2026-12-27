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
 * 'rule' is foreignWorkLeadsOut (another task's work with project services, push, added
 * credentials, a list of toolGrants that is not empty, or a clearance of allow or off; push is
 * taken at a pull request in 'default' for a task from a checkout, but for an online one at a pull
 * request from a fork, from the default branch, or whose branch the forge does not say),
 * foreignWorkNamesNoRights (another task's work and no rights named), rejectWithPush,
 * rejectOverOwnWork, pushWithoutOwnWork (which gives way at such a pull request too), exceedsParent
 * (a start through a task's endpoint asking more than the starting task holds), serverNotListed
 * (toolGrants names a service or server the project file does not list) or toolNotReleased
 * (toolGrants names an entry the project file does not release for it). 'detail' names the part
 * that breaks it, the first one found: `toolGrants` where they are what breaks foreignWorkLeadsOut,
 * the name for serverNotListed, the name, a blank and the entry for toolNotReleased, and
 * `toolGrants`, a blank and the same for a grant that exceedsParent, such as `toolGrants planner
 * tools getStory`. No name holds a blank, so what stands after the name's blank is the entry. An
 * entry is its place in ToolGrant, a blank and its value: `tools getStory`, `patterns set.*`,
 * `access write`, `resources.names &lt;name&gt;`, `resources.patterns &lt;pattern&gt;`,
 * `prompts.names &lt;name&gt;`, `prompts.patterns &lt;pattern&gt;` or `sampling true`.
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
