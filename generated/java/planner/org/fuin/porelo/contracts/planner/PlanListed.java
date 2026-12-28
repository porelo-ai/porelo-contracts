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
 * One plan of a project, as getProjectPlans lists it.
 *
 * @param id The member id.
 * @param name The plan's name as the person gave it; absent while it has none.
 * @param state The member state.
 * @param started When the plan started; for a draft, when it was made.
 * @param ended When the plan ended, for an ended plan alone.
 */
public record PlanListed(
        String id, @Nullable String name, String state, String started, @Nullable String ended)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<PlanListed> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String id = members_.required("id", Shapes.TEXT);
                        final String name = members_.optional("name", Shapes.TEXT);
                        final String state = members_.required("state", Shapes.TEXT);
                        final String started = members_.required("started", Shapes.TEXT);
                        final String ended = members_.optional("ended", Shapes.TEXT);
                        if (!members_.sound() || id == null || state == null || started == null) {
                            return null;
                        }
                        return new PlanListed(id, name, state, started, ended);
                    });

    /** Refuses a missing member and copies the lists. */
    public PlanListed {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(state, "state");
        Objects.requireNonNull(started, "started");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PlanListed> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("id", this.id);
        if (this.name != null) {
            document.put("name", this.name);
        }
        document.put("state", this.state);
        document.put("started", this.started);
        if (this.ended != null) {
            document.put("ended", this.ended);
        }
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
                .id(this.id)
                .name(this.name)
                .state(this.state)
                .started(this.started)
                .ended(this.ended);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PlanListed[id, name, state, started, ended]";
    }

    /** The words {@code state} has today; a reader passes over one it does not know. */
    public static final class StateWords {
        /** DRAFT. */
        public static final String DRAFT = "DRAFT";

        /** RUNNING. */
        public static final String RUNNING = "RUNNING";

        /** ENDED. */
        public static final String ENDED = "ENDED";

        private StateWords() {
            throw new UnsupportedOperationException("Utility class");
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String id;
        private @Nullable String name;
        private @Nullable String state;
        private @Nullable String started;
        private @Nullable String ended;

        private Builder() {}

        /**
         * Sets id.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder id(final String value) {
            this.id = value;
            return this;
        }

        /**
         * Sets name.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder name(final @Nullable String value) {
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
         * Sets started.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder started(final String value) {
            this.started = value;
            return this;
        }

        /**
         * Sets ended.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder ended(final @Nullable String value) {
            this.ended = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PlanListed build() {
            return new PlanListed(
                    Objects.requireNonNull(this.id, "id"),
                    this.name,
                    Objects.requireNonNull(this.state, "state"),
                    Objects.requireNonNull(this.started, "started"),
                    this.ended);
        }
    }
}
