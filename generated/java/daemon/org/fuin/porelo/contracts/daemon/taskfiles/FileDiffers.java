package org.fuin.porelo.contracts.daemon.taskfiles;

import java.io.Serial;
import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.http.ContractException;
import org.fuin.porelo.contracts.http.ErrorKind;
import org.jspecify.annotations.Nullable;

/**
 * The parts did not add up to the sha256 that was said, or ran past 'bytes'. Nothing was placed.
 */
public final class FileDiffers extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<FileDiffers> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String expected = members_.required("expected", Shapes.TEXT);
                        final String actual = members_.required("actual", Shapes.TEXT);
                        if (!members_.sound() || expected == null || actual == null) {
                            return null;
                        }
                        return new FileDiffers(expected, actual);
                    });
    private final transient String expected;
    private final transient String actual;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param expected The member expected.
     * @param actual The member actual.
     */
    public FileDiffers(final String expected, final String actual) {
        super("FileDiffers", ErrorKind.INVALID.status(), parameters_(expected, actual));
        this.expected = expected;
        this.actual = actual;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final FileDiffers typed = Shapes.read(SHAPE, answered.parameters()).value();
        if (typed == null) {
            return answered;
        }
        typed.initCause(answered);
        return typed;
    }

    /**
     * Gives expected.
     *
     * @return The member expected.
     */
    public String expected() {
        return expected;
    }

    /**
     * Gives actual.
     *
     * @return The member actual.
     */
    public String actual() {
        return actual;
    }

    private static Map<String, @Nullable Object> parameters_(
            final String expected, final String actual) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("expected", expected);
        document_.put("actual", actual);
        return document_;
    }
}
