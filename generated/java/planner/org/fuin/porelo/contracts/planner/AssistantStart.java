package org.fuin.porelo.contracts.planner;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * What the project's `project.yml` still lacks for the person's assistant.
 *
 * @param projectFileLines The lines to stand in `project.yml`, in the file's order, so that they
 *     can be copied as they are; empty when nothing is missing. They hold the planner's own entries
 *     alone: `signed`, and under `tools` the entry `planner` with its `access` and its `tools`, the
 *     parent keys included. `tools` names every operation the assistant is given, those that read
 *     too, since Porelo grants a tool by name only where the file names it. Each is whole: where a
 *     line of that key stands already, this one replaces it and names again what stands in it.
 *     Nothing else of the file is ever among them, nor a fault found reading it.
 */
public record AssistantStart(List<String> projectFileLines) implements WireRecord {

    /** How it is read. */
    public static final Shape<AssistantStart> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<String> projectFileLines =
                                members_.required("projectFileLines", Shapes.list(Shapes.TEXT));
                        if (!members_.sound() || projectFileLines == null) {
                            return null;
                        }
                        return new AssistantStart(projectFileLines);
                    });

    /** Refuses a missing member and copies the lists. */
    public AssistantStart {
        projectFileLines = List.copyOf(projectFileLines);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<AssistantStart> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("projectFileLines", this.projectFileLines);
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
        return new Builder().projectFileLines(this.projectFileLines);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "AssistantStart[projectFileLines]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<String> projectFileLines;

        private Builder() {}

        /**
         * Sets projectFileLines.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder projectFileLines(final List<String> value) {
            this.projectFileLines = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public AssistantStart build() {
            return new AssistantStart(
                    Objects.requireNonNull(this.projectFileLines, "projectFileLines"));
        }
    }
}
