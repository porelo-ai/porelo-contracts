package org.fuin.porelo.contracts.planner;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * An agent's Porelo task, absent before its start: its machine, its project on Porelo and its name,
 * which together open its terminal.
 *
 * @param machine The member machine.
 * @param project The member project.
 * @param name The member name.
 */
public record AnalysisTask(String machine, String project, String name) implements WireRecord {

    /** How it is read. */
    public static final Shape<AnalysisTask> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String machine = members_.required("machine", Shapes.TEXT);
                        final String project = members_.required("project", Shapes.TEXT);
                        final String name = members_.required("name", Shapes.TEXT);
                        if (!members_.sound()
                                || machine == null
                                || project == null
                                || name == null) {
                            return null;
                        }
                        return new AnalysisTask(machine, project, name);
                    });

    /** Refuses a missing member and copies the lists. */
    public AnalysisTask {
        Objects.requireNonNull(machine, "machine");
        Objects.requireNonNull(project, "project");
        Objects.requireNonNull(name, "name");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<AnalysisTask> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("machine", this.machine);
        document.put("project", this.project);
        document.put("name", this.name);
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
        return new Builder().machine(this.machine).project(this.project).name(this.name);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "AnalysisTask[machine, project, name]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String machine;
        private @Nullable String project;
        private @Nullable String name;

        private Builder() {}

        /**
         * Sets machine.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder machine(final String value) {
            this.machine = value;
            return this;
        }

        /**
         * Sets project.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder project(final String value) {
            this.project = value;
            return this;
        }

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
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public AnalysisTask build() {
            return new AnalysisTask(
                    Objects.requireNonNull(this.machine, "machine"),
                    Objects.requireNonNull(this.project, "project"),
                    Objects.requireNonNull(this.name, "name"));
        }
    }
}
