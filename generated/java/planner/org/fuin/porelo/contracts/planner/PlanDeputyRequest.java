package org.fuin.porelo.contracts.planner;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.DraftReading;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * Whether the plan's deputy is to be switched on. It carries no revision, since it sets one value
 * whole and the plan's revision moves on by itself.
 *
 * @param on True switches it on, false off.
 */
public record PlanDeputyRequest(boolean on) implements WireRecord {

    /** How it is read. */
    public static final Shape<PlanDeputyRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Boolean on = members_.required("on", Shapes.TRUTH);
                        if (!members_.sound() || on == null) {
                            return null;
                        }
                        return new PlanDeputyRequest(on);
                    });

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PlanDeputyRequest> read(final @Nullable Object document) {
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
        document.put("on", this.on);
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
        return new Builder().on(this.on);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PlanDeputyRequest[on]";
    }

    /**
     * What could be read; a member is absent when it was missing or unreadable, and the faults say
     * which.
     *
     * @param on As {@link PlanDeputyRequest#on}.
     */
    public record Draft(@Nullable Boolean on) {

        /** How it is read. */
        public static final Shape<Draft> SHAPE =
                Shapes.object(members_ -> new Draft(members_.required("on", Shapes.TRUTH)));

        /** The draft with nothing in it. */
        public static final Draft EMPTY = new Draft(null);

        /** Names the members, never a value. */
        @Override
        public String toString() {
            return "PlanDeputyRequest.Draft[on]";
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable Boolean on;

        private Builder() {}

        /**
         * Sets on.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder on(final boolean value) {
            this.on = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PlanDeputyRequest build() {
            return new PlanDeputyRequest(Objects.requireNonNull(this.on, "on"));
        }
    }
}
