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
 * How work is done in a working state.
 *
 * @param state The working state.
 * @param from The states work may start from.
 * @param done The state a story or issue reaches when the work is done.
 * @param then The state that follows the done state, or null when none does.
 * @param blocked The state a blocked work goes to, or null when none is named.
 * @param per Whether one task works the whole story or one each repository.
 * @param modes The ways the work may run, such as SHELL, AGENT or UNATTENDED.
 * @param order The work order given to the task.
 * @param models The model for each agent, in order of preference.
 * @param result What the work results in, where the rule names it: ANALYSIS or ESTIMATE, for which
 *     a start makes an analysis in place of tasks, or READINESS, a check a task makes; absent for a
 *     rule that names none.
 */
public record WorkRule(
        String state,
        List<String> from,
        String done,
        @Nullable String then,
        @Nullable String blocked,
        String per,
        List<String> modes,
        String order,
        Map<String, String> models,
        @Nullable String result)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<WorkRule> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String state = members_.required("state", Shapes.TEXT);
                        final List<String> from =
                                members_.required("from", Shapes.list(Shapes.TEXT));
                        final String done = members_.required("done", Shapes.TEXT);
                        final String then = members_.nullable("then", Shapes.TEXT);
                        final String blocked = members_.nullable("blocked", Shapes.TEXT);
                        final String per = members_.required("per", Shapes.TEXT);
                        final List<String> modes =
                                members_.required("modes", Shapes.list(Shapes.TEXT));
                        final String order = members_.required("order", Shapes.TEXT);
                        final Map<String, String> models =
                                members_.required("models", Shapes.map(Shapes.TEXT));
                        final String result = members_.optional("result", Shapes.TEXT);
                        if (!members_.sound()
                                || state == null
                                || from == null
                                || done == null
                                || per == null
                                || modes == null
                                || order == null
                                || models == null) {
                            return null;
                        }
                        return new WorkRule(
                                state, from, done, then, blocked, per, modes, order, models,
                                result);
                    });

    /** Refuses a missing member and copies the lists. */
    public WorkRule {
        Objects.requireNonNull(state, "state");
        from = List.copyOf(from);
        Objects.requireNonNull(done, "done");
        Objects.requireNonNull(per, "per");
        modes = List.copyOf(modes);
        Objects.requireNonNull(order, "order");
        models = Shapes.copy(models);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<WorkRule> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("state", this.state);
        document.put("from", this.from);
        document.put("done", this.done);
        document.put("then", this.then);
        document.put("blocked", this.blocked);
        document.put("per", this.per);
        document.put("modes", this.modes);
        document.put("order", this.order);
        document.put("models", this.models);
        if (this.result != null) {
            document.put("result", this.result);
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
                .state(this.state)
                .from(this.from)
                .done(this.done)
                .then(this.then)
                .blocked(this.blocked)
                .per(this.per)
                .modes(this.modes)
                .order(this.order)
                .models(this.models)
                .result(this.result);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "WorkRule[state, from, done, then, blocked, per, modes, order, models, result]";
    }

    /** The words {@code per} has today; a reader passes over one it does not know. */
    public static final class PerWords {
        /** story. */
        public static final String STORY = "story";

        /** repository. */
        public static final String REPOSITORY = "repository";

        private PerWords() {
            throw new UnsupportedOperationException("Utility class");
        }
    }

    /** The words {@code result} has today; a reader passes over one it does not know. */
    public static final class ResultWords {
        /** ANALYSIS. */
        public static final String ANALYSIS = "ANALYSIS";

        /** ESTIMATE. */
        public static final String ESTIMATE = "ESTIMATE";

        /** READINESS. */
        public static final String READINESS = "READINESS";

        private ResultWords() {
            throw new UnsupportedOperationException("Utility class");
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String state;
        private @Nullable List<String> from;
        private @Nullable String done;
        private @Nullable String then;
        private @Nullable String blocked;
        private @Nullable String per;
        private @Nullable List<String> modes;
        private @Nullable String order;
        private @Nullable Map<String, String> models;
        private @Nullable String result;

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
         * Sets from.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder from(final List<String> value) {
            this.from = value;
            return this;
        }

        /**
         * Sets done.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder done(final String value) {
            this.done = value;
            return this;
        }

        /**
         * Sets then.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder then(final @Nullable String value) {
            this.then = value;
            return this;
        }

        /**
         * Sets blocked.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder blocked(final @Nullable String value) {
            this.blocked = value;
            return this;
        }

        /**
         * Sets per.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder per(final String value) {
            this.per = value;
            return this;
        }

        /**
         * Sets modes.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder modes(final List<String> value) {
            this.modes = value;
            return this;
        }

        /**
         * Sets order.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder order(final String value) {
            this.order = value;
            return this;
        }

        /**
         * Sets models.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder models(final Map<String, String> value) {
            this.models = value;
            return this;
        }

        /**
         * Sets result.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder result(final @Nullable String value) {
            this.result = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public WorkRule build() {
            return new WorkRule(
                    Objects.requireNonNull(this.state, "state"),
                    Objects.requireNonNull(this.from, "from"),
                    Objects.requireNonNull(this.done, "done"),
                    this.then,
                    this.blocked,
                    Objects.requireNonNull(this.per, "per"),
                    Objects.requireNonNull(this.modes, "modes"),
                    Objects.requireNonNull(this.order, "order"),
                    Objects.requireNonNull(this.models, "models"),
                    this.result);
        }
    }
}
