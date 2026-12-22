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
 * Start of a guarded or offline task whose name's earlier work still waits at the gate: nothing was
 * created. 'commit' and 'subject' are that work's. Approve or reject it first, or start under
 * another name. In every class also while work rescued from an earlier task waits, if that task had
 * a landed base or the start names fromLanded: 'task' is then the name that work waits under,
 * &lt;task&gt;-rescued.
 */
public final class EarlierWorkWaits extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<EarlierWorkWaits> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String task = members_.required("task", Shapes.TEXT);
                        final String commit = members_.required("commit", Shapes.TEXT);
                        final String subject = members_.required("subject", Shapes.TEXT);
                        if (!members_.sound()
                                || task == null
                                || commit == null
                                || subject == null) {
                            return null;
                        }
                        return new EarlierWorkWaits(task, commit, subject);
                    });
    private final transient String task;
    private final transient String commit;
    private final transient String subject;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param task The member task.
     * @param commit The member commit.
     * @param subject The member subject.
     */
    public EarlierWorkWaits(final String task, final String commit, final String subject) {
        super("EarlierWorkWaits", ErrorKind.CONFLICT.status(), parameters_(task, commit, subject));
        this.task = task;
        this.commit = commit;
        this.subject = subject;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final EarlierWorkWaits typed = Shapes.read(SHAPE, answered.parameters()).value();
        if (typed == null) {
            return answered;
        }
        typed.initCause(answered);
        return typed;
    }

    /**
     * Gives task.
     *
     * @return The member task.
     */
    public String task() {
        return task;
    }

    /**
     * Gives commit.
     *
     * @return The member commit.
     */
    public String commit() {
        return commit;
    }

    /**
     * Gives subject.
     *
     * @return The member subject.
     */
    public String subject() {
        return subject;
    }

    private static Map<String, @Nullable Object> parameters_(
            final String task, final String commit, final String subject) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("task", task);
        document_.put("commit", commit);
        document_.put("subject", subject);
        return document_;
    }
}
