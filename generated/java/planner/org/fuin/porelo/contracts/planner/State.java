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
 * One state of the workflow.
 *
 * @param name The member name.
 * @param kind What the workflow marks the state as: CLOSED, WORKING while somebody works in it,
 *     REVIEW for the one state that waits for the person's review, else WAITING.
 * @param measured Whether moving an issue into the state needs a stage record. An open story's
 *     state is derived from its issues: building starts in the first measured open state, the open
 *     state before it is the backlog, and a story waits for review in the state of the kind REVIEW.
 * @param box The label of the box the board shows for a waiting or closed state at the top of its
 *     phase's column; a story dropped on it moves into the state. A waiting state's box takes an
 *     open story from a state before it in the workflow, in any phase, a closed state's box any
 *     open story. Absent when the state takes no drop but a working state's start, which no box
 *     stands on.
 * @param preAnalysis Whether the state is the pre-analysis, in which a story without issues, or
 *     only with issues closed as not planned, stands until its first issues are made; absent reads
 *     as false. At most one state carries it, and its `kind` is WORKING.
 */
public record State(
        String name,
        String kind,
        boolean measured,
        @Nullable String box,
        @Nullable Boolean preAnalysis)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<State> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String name = members_.required("name", Shapes.TEXT);
                        final String kind = members_.required("kind", Shapes.TEXT);
                        final Boolean measured = members_.required("measured", Shapes.TRUTH);
                        final String box = members_.optional("box", Shapes.TEXT);
                        final Boolean preAnalysis = members_.optional("preAnalysis", Shapes.TRUTH);
                        if (!members_.sound() || name == null || kind == null || measured == null) {
                            return null;
                        }
                        return new State(name, kind, measured, box, preAnalysis);
                    });

    /** Refuses a missing member and copies the lists. */
    public State {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(kind, "kind");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<State> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("name", this.name);
        document.put("kind", this.kind);
        document.put("measured", this.measured);
        if (this.box != null) {
            document.put("box", this.box);
        }
        if (this.preAnalysis != null) {
            document.put("preAnalysis", this.preAnalysis);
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
                .name(this.name)
                .kind(this.kind)
                .measured(this.measured)
                .box(this.box)
                .preAnalysis(this.preAnalysis);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "State[name, kind, measured, box, preAnalysis]";
    }

    /** The words {@code kind} has today; a reader passes over one it does not know. */
    public static final class KindWords {
        /** WAITING. */
        public static final String WAITING = "WAITING";

        /** WORKING. */
        public static final String WORKING = "WORKING";

        /** REVIEW. */
        public static final String REVIEW = "REVIEW";

        /** CLOSED. */
        public static final String CLOSED = "CLOSED";

        private KindWords() {
            throw new UnsupportedOperationException("Utility class");
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String name;
        private @Nullable String kind;
        private @Nullable Boolean measured;
        private @Nullable String box;
        private @Nullable Boolean preAnalysis;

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
         * Sets measured.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder measured(final boolean value) {
            this.measured = value;
            return this;
        }

        /**
         * Sets box.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder box(final @Nullable String value) {
            this.box = value;
            return this;
        }

        /**
         * Sets preAnalysis.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder preAnalysis(final @Nullable Boolean value) {
            this.preAnalysis = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public State build() {
            return new State(
                    Objects.requireNonNull(this.name, "name"),
                    Objects.requireNonNull(this.kind, "kind"),
                    Objects.requireNonNull(this.measured, "measured"),
                    this.box,
                    this.preAnalysis);
        }
    }
}
