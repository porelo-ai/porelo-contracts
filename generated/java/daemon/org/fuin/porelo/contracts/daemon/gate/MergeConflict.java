package org.fuin.porelo.contracts.daemon.gate;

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
 * The work does not merge onto the branch without a person's hand: nothing was made. files are
 * those in conflict.
 */
public final class MergeConflict extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<MergeConflict> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<String> files =
                                members_.required("files", Shapes.list(Shapes.TEXT));
                        if (!members_.sound() || files == null) {
                            return null;
                        }
                        return new MergeConflict(files);
                    });
    private final transient List<String> files;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param files The member files.
     */
    public MergeConflict(final List<String> files) {
        super("MergeConflict", ErrorKind.CONFLICT.status(), parameters_(files));
        this.files = files;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final MergeConflict typed = Shapes.read(SHAPE, answered.parameters()).value();
        if (typed == null) {
            return answered;
        }
        typed.initCause(answered);
        return typed;
    }

    /**
     * Gives files.
     *
     * @return The member files.
     */
    public List<String> files() {
        return files;
    }

    private static Map<String, @Nullable Object> parameters_(final List<String> files) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("files", files);
        return document_;
    }
}
