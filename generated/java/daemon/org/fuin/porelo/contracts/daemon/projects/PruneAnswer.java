package org.fuin.porelo.contracts.daemon.projects;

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
 * The answer of Prune.
 *
 * @param applied The member applied.
 * @param removes The member removes.
 * @param keeps The member keeps.
 * @param unchecked What could not be looked at, and why: a locked vault, for one.
 */
public record PruneAnswer(
        boolean applied, List<PrunedThing> removes, List<PrunedThing> keeps, List<String> unchecked)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<PruneAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Boolean applied = members_.required("applied", Shapes.TRUTH);
                        final List<PrunedThing> removes =
                                members_.required("removes", Shapes.list(PrunedThing.SHAPE));
                        final List<PrunedThing> keeps =
                                members_.required("keeps", Shapes.list(PrunedThing.SHAPE));
                        final List<String> unchecked =
                                members_.required("unchecked", Shapes.list(Shapes.TEXT));
                        if (!members_.sound()
                                || applied == null
                                || removes == null
                                || keeps == null
                                || unchecked == null) {
                            return null;
                        }
                        return new PruneAnswer(applied, removes, keeps, unchecked);
                    });

    /** Refuses a missing member and copies the lists. */
    public PruneAnswer {
        removes = List.copyOf(removes);
        keeps = List.copyOf(keeps);
        unchecked = List.copyOf(unchecked);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PruneAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("applied", this.applied);
        document.put("removes", Shapes.each(this.removes, each1 -> each1.toDocument()));
        document.put("keeps", Shapes.each(this.keeps, each1 -> each1.toDocument()));
        document.put("unchecked", this.unchecked);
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
                .applied(this.applied)
                .removes(this.removes)
                .keeps(this.keeps)
                .unchecked(this.unchecked);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PruneAnswer[applied, removes, keeps, unchecked]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable Boolean applied;
        private @Nullable List<PrunedThing> removes;
        private @Nullable List<PrunedThing> keeps;
        private @Nullable List<String> unchecked;

        private Builder() {}

        /**
         * Sets applied.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder applied(final boolean value) {
            this.applied = value;
            return this;
        }

        /**
         * Sets removes.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder removes(final List<PrunedThing> value) {
            this.removes = value;
            return this;
        }

        /**
         * Sets keeps.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder keeps(final List<PrunedThing> value) {
            this.keeps = value;
            return this;
        }

        /**
         * Sets unchecked.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder unchecked(final List<String> value) {
            this.unchecked = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PruneAnswer build() {
            return new PruneAnswer(
                    Objects.requireNonNull(this.applied, "applied"),
                    Objects.requireNonNull(this.removes, "removes"),
                    Objects.requireNonNull(this.keeps, "keeps"),
                    Objects.requireNonNull(this.unchecked, "unchecked"));
        }
    }
}
