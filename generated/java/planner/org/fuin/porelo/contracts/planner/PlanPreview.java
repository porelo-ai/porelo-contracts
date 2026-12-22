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
 * A running plan as given inputs would place it; nothing of it is saved.
 *
 * @param revision The plan's revision the preview was computed at.
 * @param ends Each story of the preview's scope, and each issue of no story it holds, with its
 *     baseline, ends and milestones.
 * @param critical The critical path's groups, those whose placement is `critical`, in the order
 *     they end, the one that ends last at the end.
 * @param moved Each group placed both in the plan and in the preview whose lane, start or end
 *     differs.
 * @param placements Every placement in order, only when asked for with `placements=true`.
 */
public record PlanPreview(
        long revision,
        List<PlanStory> ends,
        List<String> critical,
        List<PlanMove> moved,
        @Nullable List<PlanPlacement> placements)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<PlanPreview> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Long revision = members_.required("revision", Shapes.WHOLE);
                        final List<PlanStory> ends =
                                members_.required("ends", Shapes.list(PlanStory.SHAPE));
                        final List<String> critical =
                                members_.required("critical", Shapes.list(Shapes.TEXT));
                        final List<PlanMove> moved =
                                members_.required("moved", Shapes.list(PlanMove.SHAPE));
                        final List<PlanPlacement> placements =
                                members_.optional("placements", Shapes.list(PlanPlacement.SHAPE));
                        if (!members_.sound()
                                || revision == null
                                || ends == null
                                || critical == null
                                || moved == null) {
                            return null;
                        }
                        return new PlanPreview(revision, ends, critical, moved, placements);
                    });

    /** Refuses a missing member and copies the lists. */
    public PlanPreview {
        ends = List.copyOf(ends);
        critical = List.copyOf(critical);
        moved = List.copyOf(moved);
        placements = placements == null ? null : List.copyOf(placements);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PlanPreview> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("revision", this.revision);
        document.put("ends", Shapes.each(this.ends, each1 -> each1.toDocument()));
        document.put("critical", this.critical);
        document.put("moved", Shapes.each(this.moved, each1 -> each1.toDocument()));
        if (this.placements != null) {
            document.put("placements", Shapes.each(this.placements, each1 -> each1.toDocument()));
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
                .revision(this.revision)
                .ends(this.ends)
                .critical(this.critical)
                .moved(this.moved)
                .placements(this.placements);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PlanPreview[revision, ends, critical, moved, placements]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable Long revision;
        private @Nullable List<PlanStory> ends;
        private @Nullable List<String> critical;
        private @Nullable List<PlanMove> moved;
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
         * Sets ends.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder ends(final List<PlanStory> value) {
            this.ends = value;
            return this;
        }

        /**
         * Sets critical.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder critical(final List<String> value) {
            this.critical = value;
            return this;
        }

        /**
         * Sets moved.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder moved(final List<PlanMove> value) {
            this.moved = value;
            return this;
        }

        /**
         * Sets placements.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder placements(final @Nullable List<PlanPlacement> value) {
            this.placements = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PlanPreview build() {
            return new PlanPreview(
                    Objects.requireNonNull(this.revision, "revision"),
                    Objects.requireNonNull(this.ends, "ends"),
                    Objects.requireNonNull(this.critical, "critical"),
                    Objects.requireNonNull(this.moved, "moved"),
                    this.placements);
        }
    }
}
