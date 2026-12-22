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
 * A project's workflow.
 *
 * @param revision The store's revision the answer was read at; opaque to the window, which compares
 *     it only for equality. At most 200 printable characters without spaces, however many
 *     repositories the project has, since the window sends it back as the `Last-Event-ID` header.
 * @param confirmedAt As the Board's confirmedAt, at the time of this read.
 * @param lookFailure Why the planner's last look at the tracker failed. The board stays as
 *     confirmedAt says; the planner looks again by itself, for a rate limit not before retryAt.
 *     Absent after a look that answered.
 * @param tracker Where the planner keeps a project's stories and issues.
 * @param states The states in workflow order.
 * @param phases The board's columns in order.
 * @param faults What was found wrong reading the workflow, and each story, issue or reference left
 *     out because it could not be read, in the planner's words. The rest of the board is answered.
 * @param reasons Whether the store keeps a move's `reason` with the item it closes; a window offers
 *     the reason only when true and reads an answer without it as false.
 */
public record Workflow(
        String revision,
        @Nullable String confirmedAt,
        @Nullable LookFailure lookFailure,
        Tracker tracker,
        List<State> states,
        List<Phase> phases,
        List<String> faults,
        boolean reasons)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<Workflow> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String revision = members_.required("revision", Shapes.TEXT);
                        final String confirmedAt = members_.nullable("confirmedAt", Shapes.TEXT);
                        final LookFailure lookFailure =
                                members_.optional("lookFailure", LookFailure.SHAPE);
                        final Tracker tracker = members_.required("tracker", Tracker.SHAPE);
                        final List<State> states =
                                members_.required("states", Shapes.list(State.SHAPE));
                        final List<Phase> phases =
                                members_.required("phases", Shapes.list(Phase.SHAPE));
                        final List<String> faults =
                                members_.required("faults", Shapes.list(Shapes.TEXT));
                        final Boolean reasons = members_.required("reasons", Shapes.TRUTH);
                        if (!members_.sound()
                                || revision == null
                                || tracker == null
                                || states == null
                                || phases == null
                                || faults == null
                                || reasons == null) {
                            return null;
                        }
                        return new Workflow(
                                revision,
                                confirmedAt,
                                lookFailure,
                                tracker,
                                states,
                                phases,
                                faults,
                                reasons);
                    });

    /** Refuses a missing member and copies the lists. */
    public Workflow {
        Objects.requireNonNull(revision, "revision");
        Objects.requireNonNull(tracker, "tracker");
        states = List.copyOf(states);
        phases = List.copyOf(phases);
        faults = List.copyOf(faults);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<Workflow> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("revision", this.revision);
        document.put("confirmedAt", this.confirmedAt);
        if (this.lookFailure != null) {
            document.put("lookFailure", this.lookFailure.toDocument());
        }
        document.put("tracker", this.tracker.toDocument());
        document.put("states", Shapes.each(this.states, each1 -> each1.toDocument()));
        document.put("phases", Shapes.each(this.phases, each1 -> each1.toDocument()));
        document.put("faults", this.faults);
        document.put("reasons", this.reasons);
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
                .confirmedAt(this.confirmedAt)
                .lookFailure(this.lookFailure)
                .tracker(this.tracker)
                .states(this.states)
                .phases(this.phases)
                .faults(this.faults)
                .reasons(this.reasons);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "Workflow[revision, confirmedAt, lookFailure, tracker, states, phases, faults,"
                   + " reasons]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String revision;
        private @Nullable String confirmedAt;
        private @Nullable LookFailure lookFailure;
        private @Nullable Tracker tracker;
        private @Nullable List<State> states;
        private @Nullable List<Phase> phases;
        private @Nullable List<String> faults;
        private @Nullable Boolean reasons;

        private Builder() {}

        /**
         * Sets revision.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder revision(final String value) {
            this.revision = value;
            return this;
        }

        /**
         * Sets confirmedAt.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder confirmedAt(final @Nullable String value) {
            this.confirmedAt = value;
            return this;
        }

        /**
         * Sets lookFailure.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder lookFailure(final @Nullable LookFailure value) {
            this.lookFailure = value;
            return this;
        }

        /**
         * Sets tracker.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder tracker(final Tracker value) {
            this.tracker = value;
            return this;
        }

        /**
         * Sets states.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder states(final List<State> value) {
            this.states = value;
            return this;
        }

        /**
         * Sets phases.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder phases(final List<Phase> value) {
            this.phases = value;
            return this;
        }

        /**
         * Sets faults.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder faults(final List<String> value) {
            this.faults = value;
            return this;
        }

        /**
         * Sets reasons.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder reasons(final boolean value) {
            this.reasons = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public Workflow build() {
            return new Workflow(
                    Objects.requireNonNull(this.revision, "revision"),
                    this.confirmedAt,
                    this.lookFailure,
                    Objects.requireNonNull(this.tracker, "tracker"),
                    Objects.requireNonNull(this.states, "states"),
                    Objects.requireNonNull(this.phases, "phases"),
                    Objects.requireNonNull(this.faults, "faults"),
                    Objects.requireNonNull(this.reasons, "reasons"));
        }
    }
}
