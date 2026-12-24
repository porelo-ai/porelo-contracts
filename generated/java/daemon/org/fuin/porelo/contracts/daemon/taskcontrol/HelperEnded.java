package org.fuin.porelo.contracts.daemon.taskcontrol;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * A helper of a task that ended for want of memory.
 *
 * @param name Which helper of a task an entry is about. See HelperEnded.name. - `gate`: Takes the
 *     task's pushes; without it nothing can be pushed. - `broker`: Lends the agent its provider's
 *     credentials; its relay counts as this helper. - `repository`: Lends the credentials of the
 *     package repositories; its relay counts as this helper. - `clearance`: Watches the connections
 *     the task's network block stops, and asks a person where it is set to. - `mcp`: Serves the
 *     task's MCP tools. - `egress`: Answers the task's name lookups and carries its web
 *     connections; without it the task reaches no name.
 * @param endedBy Which memory was short when a helper ended. See HelperEnded.endedBy. -
 *     `helper_memory_limit`: The helper reached the bound Porelo sets for it. -
 *     `person_memory_limit`: The person's work together reached the memory bound the host sets for
 *     each person. - `machine_memory`: The machine had no memory left. - `memory`: Memory was the
 *     reason and the bound is not known, as when porelod was not running at that moment.
 */
public record HelperEnded(String name, String endedBy) implements WireRecord {

    /** How it is read. */
    public static final Shape<HelperEnded> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String name = members_.required("name", Shapes.TEXT);
                        final String endedBy = members_.required("endedBy", Shapes.TEXT);
                        if (!members_.sound() || name == null || endedBy == null) {
                            return null;
                        }
                        return new HelperEnded(name, endedBy);
                    });

    /** Refuses a missing member and copies the lists. */
    public HelperEnded {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(endedBy, "endedBy");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<HelperEnded> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("name", this.name);
        document.put("endedBy", this.endedBy);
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
        return new Builder().name(this.name).endedBy(this.endedBy);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "HelperEnded[name, endedBy]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String name;
        private @Nullable String endedBy;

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
         * Sets endedBy.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder endedBy(final String value) {
            this.endedBy = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public HelperEnded build() {
            return new HelperEnded(
                    Objects.requireNonNull(this.name, "name"),
                    Objects.requireNonNull(this.endedBy, "endedBy"));
        }
    }
}
