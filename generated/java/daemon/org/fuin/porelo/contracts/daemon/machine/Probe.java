package org.fuin.porelo.contracts.daemon.machine;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * One thing outside Porelo that a task depends on.
 *
 * @param name What is being reported, as an operator would name it.
 * @param state OK, DEGRADED, MISSING or UNKNOWN. UNKNOWN is its own state rather than the good
 *     case: a probe that guesses well is indistinguishable from one that works.
 * @param detail What was found, in one line.
 * @param action The single next action. "" only when the state is OK - a probe that fails and names
 *     nothing to do about it cannot be constructed on this side, so an interface may render this
 *     without checking whether it is there.
 */
public record Probe(String name, String state, String detail, String action) implements WireRecord {

    /** How it is read. */
    public static final Shape<Probe> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String name = members_.required("name", Shapes.TEXT);
                        final String state = members_.required("state", Shapes.TEXT);
                        final String detail = members_.required("detail", Shapes.TEXT);
                        final String action = members_.required("action", Shapes.TEXT);
                        if (!members_.sound()
                                || name == null
                                || state == null
                                || detail == null
                                || action == null) {
                            return null;
                        }
                        return new Probe(name, state, detail, action);
                    });

    /** Refuses a missing member and copies the lists. */
    public Probe {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(state, "state");
        Objects.requireNonNull(detail, "detail");
        Objects.requireNonNull(action, "action");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<Probe> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("name", this.name);
        document.put("state", this.state);
        document.put("detail", this.detail);
        document.put("action", this.action);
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
                .state(this.state)
                .detail(this.detail)
                .action(this.action);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "Probe[name, state, detail, action]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String name;
        private @Nullable String state;
        private @Nullable String detail;
        private @Nullable String action;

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
         * Sets state.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder state(final String value) {
            this.state = value;
            return this;
        }

        /**
         * Sets detail.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder detail(final String value) {
            this.detail = value;
            return this;
        }

        /**
         * Sets action.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder action(final String value) {
            this.action = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public Probe build() {
            return new Probe(
                    Objects.requireNonNull(this.name, "name"),
                    Objects.requireNonNull(this.state, "state"),
                    Objects.requireNonNull(this.detail, "detail"),
                    Objects.requireNonNull(this.action, "action"));
        }
    }
}
