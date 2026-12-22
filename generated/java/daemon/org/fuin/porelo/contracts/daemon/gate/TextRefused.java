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
 * A text broke a rule; rule names it, never the text itself: "empty" for a blank text, and a rule
 * of the path begins with "path: ", such as "path: empty".
 */
public final class TextRefused extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<TextRefused> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String rule = members_.required("rule", Shapes.TEXT);
                        if (!members_.sound() || rule == null) {
                            return null;
                        }
                        return new TextRefused(rule);
                    });
    private final transient String rule;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param rule The member rule.
     */
    public TextRefused(final String rule) {
        super("TextRefused", ErrorKind.INVALID.status(), parameters_(rule));
        this.rule = rule;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final TextRefused typed = Shapes.read(SHAPE, answered.parameters()).value();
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

    private static Map<String, @Nullable Object> parameters_(final String rule) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("rule", rule);
        return document_;
    }
}
