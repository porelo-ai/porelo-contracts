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
 * A plan's deputy, which runs only while the person has it switched on; a draft's says OFF with
 * empty lists.
 *
 * @param state OFF: switched off, or the plan is a draft or ended, whatever was switched last, so
 *     none is started and no answer or report of one is taken. STARTING: switched on, and its task
 *     has not called yet. RUNNING: switched on, and its task is live. NOT_RUNNING: switched on, and
 *     none is live for the reason `why` names, one that fell silent included; one starts by itself
 *     once the reason is gone, and the plan goes on meanwhile. Whatever the state but RUNNING, the
 *     last of `ran` without `until` may be a task that is stopped and not gone yet, which takes no
 *     part any more.
 * @param why Why it does not run, in plain words for the person, never empty, Porelo's own words at
 *     its end where Porelo refused the start; the planner adds no name, no account and no path of
 *     its own. Present exactly with NOT_RUNNING.
 * @param switches Each time the person switched it on or off, in their order; the plan's end is
 *     none of them. Of a long history the oldest entries may be dropped, as of `ran` and `acts`, so
 *     `state` alone says what holds now.
 * @param ran Each time it ran, in their order.
 * @param acts Each answer and each report, in their order; a report of a task with several issues
 *     is one act for each.
 */
public record PlanDeputy(
        String state,
        @Nullable String why,
        List<PlanDeputySwitch> switches,
        List<PlanDeputyRun> ran,
        List<PlanDeputyAct> acts)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<PlanDeputy> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String state = members_.required("state", Shapes.TEXT);
                        final String why = members_.optional("why", Shapes.TEXT);
                        final List<PlanDeputySwitch> switches =
                                members_.required("switches", Shapes.list(PlanDeputySwitch.SHAPE));
                        final List<PlanDeputyRun> ran =
                                members_.required("ran", Shapes.list(PlanDeputyRun.SHAPE));
                        final List<PlanDeputyAct> acts =
                                members_.required("acts", Shapes.list(PlanDeputyAct.SHAPE));
                        if (!members_.sound()
                                || state == null
                                || switches == null
                                || ran == null
                                || acts == null) {
                            return null;
                        }
                        return new PlanDeputy(state, why, switches, ran, acts);
                    });

    /** Refuses a missing member and copies the lists. */
    public PlanDeputy {
        Objects.requireNonNull(state, "state");
        switches = List.copyOf(switches);
        ran = List.copyOf(ran);
        acts = List.copyOf(acts);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PlanDeputy> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("state", this.state);
        if (this.why != null) {
            document.put("why", this.why);
        }
        document.put("switches", Shapes.each(this.switches, each1 -> each1.toDocument()));
        document.put("ran", Shapes.each(this.ran, each1 -> each1.toDocument()));
        document.put("acts", Shapes.each(this.acts, each1 -> each1.toDocument()));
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
                .state(this.state)
                .why(this.why)
                .switches(this.switches)
                .ran(this.ran)
                .acts(this.acts);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PlanDeputy[state, why, switches, ran, acts]";
    }

    /** The words {@code state} has today; a reader passes over one it does not know. */
    public static final class StateWords {
        /** OFF. */
        public static final String OFF = "OFF";

        /** STARTING. */
        public static final String STARTING = "STARTING";

        /** RUNNING. */
        public static final String RUNNING = "RUNNING";

        /** NOT_RUNNING. */
        public static final String NOT_RUNNING = "NOT_RUNNING";

        private StateWords() {
            throw new UnsupportedOperationException("Utility class");
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String state;
        private @Nullable String why;
        private @Nullable List<PlanDeputySwitch> switches;
        private @Nullable List<PlanDeputyRun> ran;
        private @Nullable List<PlanDeputyAct> acts;

        private Builder() {}

        /**
         * Sets state.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder state(final String value) {
            this.state = value;
            return this;
        }

        /**
         * Sets why.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder why(final @Nullable String value) {
            this.why = value;
            return this;
        }

        /**
         * Sets switches.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder switches(final List<PlanDeputySwitch> value) {
            this.switches = value;
            return this;
        }

        /**
         * Sets ran.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder ran(final List<PlanDeputyRun> value) {
            this.ran = value;
            return this;
        }

        /**
         * Sets acts.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder acts(final List<PlanDeputyAct> value) {
            this.acts = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PlanDeputy build() {
            return new PlanDeputy(
                    Objects.requireNonNull(this.state, "state"),
                    this.why,
                    Objects.requireNonNull(this.switches, "switches"),
                    Objects.requireNonNull(this.ran, "ran"),
                    Objects.requireNonNull(this.acts, "acts"));
        }
    }
}
