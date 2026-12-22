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
 * Start refuses an actual container name held by another task or unrecognized state, before task
 * files, helpers or secrets are made. project and task are the requested logical owner. Optional
 * ownerProject and ownerTask identify the proven owner; absence means occupied with unknown
 * ownership. Optional blocking is the path in the account's state that holds the name when no owner
 * is proved, with every control or format character shown as '?'; transport state Porelo does not
 * recognize is cleared as 'porelo doctor' on that machine says. Otherwise choose another task name.
 * The CLI answers exit 64 for the same refusal.
 */
public final class ContainerNameTaken extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<ContainerNameTaken> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String container = members_.required("container", Shapes.TEXT);
                        final String project = members_.required("project", Shapes.TEXT);
                        final String task = members_.required("task", Shapes.TEXT);
                        final String ownerProject = members_.optional("ownerProject", Shapes.TEXT);
                        final String ownerTask = members_.optional("ownerTask", Shapes.TEXT);
                        final String blocking = members_.optional("blocking", Shapes.TEXT);
                        if (!members_.sound()
                                || container == null
                                || project == null
                                || task == null) {
                            return null;
                        }
                        return new ContainerNameTaken(
                                container, project, task, ownerProject, ownerTask, blocking);
                    });
    private final transient String container;
    private final transient String project;
    private final transient String task;
    private final transient @Nullable String ownerProject;
    private final transient @Nullable String ownerTask;
    private final transient @Nullable String blocking;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param container The member container.
     * @param project The member project.
     * @param task The member task.
     * @param ownerProject The member ownerProject.
     * @param ownerTask The member ownerTask.
     * @param blocking The member blocking.
     */
    public ContainerNameTaken(
            final String container,
            final String project,
            final String task,
            final @Nullable String ownerProject,
            final @Nullable String ownerTask,
            final @Nullable String blocking) {
        super(
                "ContainerNameTaken",
                ErrorKind.CONFLICT.status(),
                parameters_(container, project, task, ownerProject, ownerTask, blocking));
        this.container = container;
        this.project = project;
        this.task = task;
        this.ownerProject = ownerProject;
        this.ownerTask = ownerTask;
        this.blocking = blocking;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final ContainerNameTaken typed = Shapes.read(SHAPE, answered.parameters()).value();
        if (typed == null) {
            return answered;
        }
        typed.initCause(answered);
        return typed;
    }

    /**
     * Gives container.
     *
     * @return The member container.
     */
    public String container() {
        return container;
    }

    /**
     * Gives project.
     *
     * @return The member project.
     */
    public String project() {
        return project;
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
     * Gives ownerProject.
     *
     * @return The member ownerProject.
     */
    public @Nullable String ownerProject() {
        return ownerProject;
    }

    /**
     * Gives ownerTask.
     *
     * @return The member ownerTask.
     */
    public @Nullable String ownerTask() {
        return ownerTask;
    }

    /**
     * Gives blocking.
     *
     * @return The member blocking.
     */
    public @Nullable String blocking() {
        return blocking;
    }

    private static Map<String, @Nullable Object> parameters_(
            final String container,
            final String project,
            final String task,
            final @Nullable String ownerProject,
            final @Nullable String ownerTask,
            final @Nullable String blocking) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("container", container);
        document_.put("project", project);
        document_.put("task", task);
        if (ownerProject != null) {
            document_.put("ownerProject", ownerProject);
        }
        if (ownerTask != null) {
            document_.put("ownerTask", ownerTask);
        }
        if (blocking != null) {
            document_.put("blocking", blocking);
        }
        return document_;
    }
}
