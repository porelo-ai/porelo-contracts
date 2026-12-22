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
 * The placements the plan's inputs give, at the plan's revision.
 *
 * @param revision The member revision.
 * @param placements The member placements.
 */
public record PlanPlacements(long revision, List<PlanPlacement> placements) implements WireRecord {

    /** How it is read. */
    public static final Shape<PlanPlacements> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Long revision = members_.required("revision", Shapes.WHOLE);
                        final List<PlanPlacement> placements =
                                members_.required("placements", Shapes.list(PlanPlacement.SHAPE));
                        if (!members_.sound() || revision == null || placements == null) {
                            return null;
                        }
                        return new PlanPlacements(revision, placements);
                    });

    /** Refuses a missing member and copies the lists. */
    public PlanPlacements {
        placements = List.copyOf(placements);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PlanPlacements> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("revision", this.revision);
        document.put("placements", Shapes.each(this.placements, each1 -> each1.toDocument()));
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
        return new Builder().revision(this.revision).placements(this.placements);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PlanPlacements[revision, placements]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable Long revision;
        private @Nullable List<PlanPlacement> placements;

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
         * Sets placements.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder placements(final List<PlanPlacement> value) {
            this.placements = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PlanPlacements build() {
            return new PlanPlacements(
                    Objects.requireNonNull(this.revision, "revision"),
                    Objects.requireNonNull(this.placements, "placements"));
        }
    }
}
