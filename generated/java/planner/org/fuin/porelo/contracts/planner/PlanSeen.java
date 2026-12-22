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
 * The plan's revision the person saw.
 *
 * @param revision The member revision.
 */
public record PlanSeen(long revision) implements WireRecord {

    /** How it is read. */
    public static final Shape<PlanSeen> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Long revision = members_.required("revision", Shapes.WHOLE);
                        if (!members_.sound() || revision == null) {
                            return null;
                        }
                        return new PlanSeen(revision);
                    });

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PlanSeen> read(final @Nullable Object document) {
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
        document.put("revision", this.revision);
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
        return new Builder().revision(this.revision);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PlanSeen[revision]";
    }

    /**
     * What could be read; a member is absent when it was missing or unreadable, and the faults say
     * which.
     *
     * @param revision As {@link PlanSeen#revision}.
     */
    public record Draft(@Nullable Long revision) {

        /** How it is read. */
        public static final Shape<Draft> SHAPE =
                Shapes.object(members_ -> new Draft(members_.required("revision", Shapes.WHOLE)));

        /** The draft with nothing in it. */
        public static final Draft EMPTY = new Draft(null);

        /** Names the members, never a value. */
        @Override
        public String toString() {
            return "PlanSeen.Draft[revision]";
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable Long revision;

        private Builder() {}

        /**
         * Sets revision.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder revision(final long value) {
            this.revision = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PlanSeen build() {
            return new PlanSeen(Objects.requireNonNull(this.revision, "revision"));
        }
    }
}
