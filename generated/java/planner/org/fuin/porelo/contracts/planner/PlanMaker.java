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
 * Who made a change: a kind, and for a task its role and its offer, or the label its call was
 * certified under when no offer names it; never a person's or an account's name.
 *
 * @param kind The member kind.
 * @param role The role of a task that made the change, absent when no offer names the task.
 * @param task The offer of a task that made the change, or its label when no offer names it.
 */
public record PlanMaker(String kind, @Nullable String role, @Nullable String task)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<PlanMaker> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String kind = members_.required("kind", Shapes.TEXT);
                        final String role = members_.optional("role", Shapes.TEXT);
                        final String task = members_.optional("task", Shapes.TEXT);
                        if (!members_.sound() || kind == null) {
                            return null;
                        }
                        return new PlanMaker(kind, role, task);
                    });

    /** Refuses a missing member and copies the lists. */
    public PlanMaker {
        Objects.requireNonNull(kind, "kind");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PlanMaker> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("kind", this.kind);
        if (this.role != null) {
            document.put("role", this.role);
        }
        if (this.task != null) {
            document.put("task", this.task);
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
        return new Builder().kind(this.kind).role(this.role).task(this.task);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PlanMaker[kind, role, task]";
    }

    /** The words {@code kind} has today; a reader passes over one it does not know. */
    public static final class KindWords {
        /** PERSON. */
        public static final String PERSON = "PERSON";

        /** DEPUTY. */
        public static final String DEPUTY = "DEPUTY";

        /** ASSISTANT. */
        public static final String ASSISTANT = "ASSISTANT";

        /** TASK. */
        public static final String TASK = "TASK";

        /** PLANNER. */
        public static final String PLANNER = "PLANNER";

        /** OUTSIDE. */
        public static final String OUTSIDE = "OUTSIDE";

        private KindWords() {
            throw new UnsupportedOperationException("Utility class");
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String kind;
        private @Nullable String role;
        private @Nullable String task;

        private Builder() {}

        /**
         * Sets kind.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder kind(final String value) {
            this.kind = value;
            return this;
        }

        /**
         * Sets role.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder role(final @Nullable String value) {
            this.role = value;
            return this;
        }

        /**
         * Sets task.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder task(final @Nullable String value) {
            this.task = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PlanMaker build() {
            return new PlanMaker(Objects.requireNonNull(this.kind, "kind"), this.role, this.task);
        }
    }
}
