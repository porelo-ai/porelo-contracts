package org.fuin.porelo.contracts.planner;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.DraftReading;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * A role of the project's tasks, as its work rules define it: a name, how its task ends and the
 * parts of a start. The planner knows no role by its name, so a role a project adds is served like
 * any other; Porelo is never handed a role, only the parts.
 *
 * @param name The role's name in the project's work rules, shown as given; the work rules load no
 *     name that holds a control character or a format character, such as one that changes the
 *     direction of text.
 * @param endKind How a task of the role ends, from the planner's fixed list: it pushes work,
 *     reports findings, gives points at a place, or hands back a result. A role that may reject
 *     ends as GIVES_POINTS and holds reject among its rights.
 * @param workspace The kind of the role's workspace, in the words Porelo's task row records it by:
 *     the task's own work, another task's work, read only for one repository or for all, or no
 *     workspace. Shown only; a start order tells the workspace by Start's own members.
 * @param readLanded Whether a task of the role also reads the forwarded work of the tasks whose
 *     build it reads.
 * @param projectServices Whether a task of the role has the project's services; never true for
 *     another task's work.
 * @param rights The role's actions and judgments in one list; empty for a role holding no right.
 */
public record TaskRole(
        String name,
        TaskEndKind endKind,
        TaskWorkspace workspace,
        boolean readLanded,
        boolean projectServices,
        List<Right> rights)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<TaskRole> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String name = members_.required("name", Shapes.TEXT);
                        final TaskEndKind endKind =
                                members_.required("endKind", Shapes.word(TaskEndKind::of));
                        final TaskWorkspace workspace =
                                members_.required("workspace", Shapes.word(TaskWorkspace::of));
                        final Boolean readLanded = members_.required("readLanded", Shapes.TRUTH);
                        final Boolean projectServices =
                                members_.required("projectServices", Shapes.TRUTH);
                        final List<Right> rights =
                                members_.required("rights", Shapes.list(Shapes.word(Right::of)));
                        if (!members_.sound()
                                || name == null
                                || endKind == null
                                || workspace == null
                                || readLanded == null
                                || projectServices == null
                                || rights == null) {
                            return null;
                        }
                        return new TaskRole(
                                name, endKind, workspace, readLanded, projectServices, rights);
                    });

    /** Refuses a missing member and copies the lists. */
    public TaskRole {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(endKind, "endKind");
        Objects.requireNonNull(workspace, "workspace");
        rights = List.copyOf(rights);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<TaskRole> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    /**
     * Reads what can be read of a document already parsed.
     *
     * @param document What Json parsed.
     * @return The draft and every fault, the same as {@link #read} gives.
     */
    public static DraftReading<Draft> readDraft(final @Nullable Object document) {
        return Shapes.readDraft(Draft.SHAPE, Draft.EMPTY, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("name", this.name);
        document.put("endKind", this.endKind.text());
        document.put("workspace", this.workspace.text());
        document.put("readLanded", this.readLanded);
        document.put("projectServices", this.projectServices);
        document.put("rights", Shapes.each(this.rights, each1 -> each1.text()));
        return document;
    }

    /**
     * Starts a builder with nothing set.
     *
     * @return The builder.
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Starts a builder with this record's members.
     *
     * @return The builder.
     */
    public Builder toBuilder() {
        return new Builder()
                .name(this.name)
                .endKind(this.endKind)
                .workspace(this.workspace)
                .readLanded(this.readLanded)
                .projectServices(this.projectServices)
                .rights(this.rights);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "TaskRole[name, endKind, workspace, readLanded, projectServices, rights]";
    }

    /**
     * What could be read; a member is absent when it was missing or unreadable, and the faults say
     * which.
     *
     * @param name As {@link TaskRole#name}.
     * @param endKind As {@link TaskRole#endKind}.
     * @param workspace As {@link TaskRole#workspace}.
     * @param readLanded As {@link TaskRole#readLanded}.
     * @param projectServices As {@link TaskRole#projectServices}.
     * @param rights As {@link TaskRole#rights}.
     */
    public record Draft(
            @Nullable String name,
            @Nullable TaskEndKind endKind,
            @Nullable TaskWorkspace workspace,
            @Nullable Boolean readLanded,
            @Nullable Boolean projectServices,
            @Nullable List<@Nullable Right> rights) {

        /** How it is read. */
        public static final Shape<Draft> SHAPE =
                Shapes.object(
                        members_ ->
                                new Draft(
                                        members_.required("name", Shapes.TEXT),
                                        members_.required("endKind", Shapes.word(TaskEndKind::of)),
                                        members_.required(
                                                "workspace", Shapes.word(TaskWorkspace::of)),
                                        members_.required("readLanded", Shapes.TRUTH),
                                        members_.required("projectServices", Shapes.TRUTH),
                                        members_.required(
                                                "rights",
                                                Shapes.draftList(Shapes.word(Right::of)))));

        /** The draft with nothing in it. */
        public static final Draft EMPTY = new Draft(null, null, null, null, null, null);

        /** Names the members, never a value. */
        @Override
        public String toString() {
            return "TaskRole.Draft[name, endKind, workspace, readLanded, projectServices, rights]";
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String name;
        private @Nullable TaskEndKind endKind;
        private @Nullable TaskWorkspace workspace;
        private @Nullable Boolean readLanded;
        private @Nullable Boolean projectServices;
        private @Nullable List<Right> rights;

        private Builder() {}

        /**
         * Sets name.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder name(final String value) {
            this.name = value;
            return this;
        }

        /**
         * Sets endKind.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder endKind(final TaskEndKind value) {
            this.endKind = value;
            return this;
        }

        /**
         * Sets workspace.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder workspace(final TaskWorkspace value) {
            this.workspace = value;
            return this;
        }

        /**
         * Sets readLanded.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder readLanded(final boolean value) {
            this.readLanded = value;
            return this;
        }

        /**
         * Sets projectServices.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder projectServices(final boolean value) {
            this.projectServices = value;
            return this;
        }

        /**
         * Sets rights.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder rights(final List<Right> value) {
            this.rights = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public TaskRole build() {
            return new TaskRole(
                    Objects.requireNonNull(this.name, "name"),
                    Objects.requireNonNull(this.endKind, "endKind"),
                    Objects.requireNonNull(this.workspace, "workspace"),
                    Objects.requireNonNull(this.readLanded, "readLanded"),
                    Objects.requireNonNull(this.projectServices, "projectServices"),
                    Objects.requireNonNull(this.rights, "rights"));
        }
    }
}
