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
 * The inputs to weigh, a further story, and the plan's revision the caller saw.
 *
 * @param inputs Inputs of a running plan. In a request a member left out stands as it is; in a
 *     variant as answered it is one the plan had none of.
 * @param story A story of the board weighed as joined to the plan; absent for none.
 * @param seen The plan's revision the person saw.
 */
public record PlanPreviewRequest(PlanInputs inputs, @Nullable String story, PlanSeen seen)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<PlanPreviewRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final PlanInputs inputs = members_.required("inputs", PlanInputs.SHAPE);
                        final String story = members_.optional("story", Shapes.TEXT);
                        final PlanSeen seen = members_.required("seen", PlanSeen.SHAPE);
                        if (!members_.sound() || inputs == null || seen == null) {
                            return null;
                        }
                        return new PlanPreviewRequest(inputs, story, seen);
                    });

    /** Refuses a missing member and copies the lists. */
    public PlanPreviewRequest {
        Objects.requireNonNull(inputs, "inputs");
        Objects.requireNonNull(seen, "seen");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PlanPreviewRequest> read(final @Nullable Object document) {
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
        document.put("inputs", this.inputs.toDocument());
        if (this.story != null) {
            document.put("story", this.story);
        }
        document.put("seen", this.seen.toDocument());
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
        return new Builder().inputs(this.inputs).story(this.story).seen(this.seen);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PlanPreviewRequest[inputs, story, seen]";
    }

    /**
     * What could be read; a member is absent when it was missing or unreadable, and the faults say
     * which.
     *
     * @param inputs As {@link PlanPreviewRequest#inputs}.
     * @param story As {@link PlanPreviewRequest#story}.
     * @param seen As {@link PlanPreviewRequest#seen}.
     */
    public record Draft(
            PlanInputs.@Nullable Draft inputs,
            @Nullable String story,
            PlanSeen.@Nullable Draft seen) {

        /** How it is read. */
        public static final Shape<Draft> SHAPE =
                Shapes.object(
                        members_ ->
                                new Draft(
                                        members_.required("inputs", PlanInputs.Draft.SHAPE),
                                        members_.optional("story", Shapes.TEXT),
                                        members_.required("seen", PlanSeen.Draft.SHAPE)));

        /** The draft with nothing in it. */
        public static final Draft EMPTY = new Draft(null, null, null);

        /** Names the members, never a value. */
        @Override
        public String toString() {
            return "PlanPreviewRequest.Draft[inputs, story, seen]";
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable PlanInputs inputs;
        private @Nullable String story;
        private @Nullable PlanSeen seen;

        private Builder() {}

        /**
         * Sets inputs.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder inputs(final PlanInputs value) {
            this.inputs = value;
            return this;
        }

        /**
         * Sets story.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder story(final @Nullable String value) {
            this.story = value;
            return this;
        }

        /**
         * Sets seen.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder seen(final PlanSeen value) {
            this.seen = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PlanPreviewRequest build() {
            return new PlanPreviewRequest(
                    Objects.requireNonNull(this.inputs, "inputs"),
                    this.story,
                    Objects.requireNonNull(this.seen, "seen"));
        }
    }
}
