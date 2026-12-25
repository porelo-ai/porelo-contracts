package org.fuin.porelo.contracts.planner;

import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.DraftReading;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The most tasks at work at once, at most what the person set.
 *
 * @param count The limit; left out, the assistant's own goes and the person's stands again, or none
 *     where the person set none.
 */
public record PlanWipChange(@Nullable Long count) implements WireRecord {

    /** How it is read. */
    public static final Shape<PlanWipChange> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Long count = members_.optional("count", Shapes.WHOLE);
                        if (!members_.sound()) {
                            return null;
                        }
                        return new PlanWipChange(count);
                    });

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PlanWipChange> read(final @Nullable Object document) {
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
        if (this.count != null) {
            document.put("count", this.count);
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
        return new Builder().count(this.count);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PlanWipChange[count]";
    }

    /**
     * What could be read; a member is absent when it was missing or unreadable, and the faults say
     * which.
     *
     * @param count As {@link PlanWipChange#count}.
     */
    public record Draft(@Nullable Long count) {

        /** How it is read. */
        public static final Shape<Draft> SHAPE =
                Shapes.object(members_ -> new Draft(members_.optional("count", Shapes.WHOLE)));

        /** The draft with nothing in it. */
        public static final Draft EMPTY = new Draft(null);

        /** Names the members, never a value. */
        @Override
        public String toString() {
            return "PlanWipChange.Draft[count]";
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable Long count;

        private Builder() {}

        /**
         * Sets count.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder count(final @Nullable Long value) {
            this.count = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PlanWipChange build() {
            return new PlanWipChange(this.count);
        }
    }
}
