package org.fuin.porelo.contracts.daemon.taskhistory;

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
 * Local hours include the UTC offset so repeated hours remain separate.
 *
 * @param state Whether there is a usage record, and whether it reads. One of `available`, `absent`,
 *     `unreadable`.
 * @param totals output includes reasoning in every format; reasoning is the part of it a format
 *     names, and absent for a format that names none. A total of tokens is input + cacheRead +
 *     cacheWrite + output, never output plus reasoning.
 * @param models The member models.
 * @param agents The member agents.
 * @param days The member days.
 * @param hours The member hours.
 */
public record Usage(
        String state,
        UsageTotals totals,
        List<UsageGroup> models,
        List<UsageGroup> agents,
        List<UsageGroup> days,
        List<UsageGroup> hours)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<Usage> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String state = members_.required("state", Shapes.TEXT);
                        final UsageTotals totals = members_.required("totals", UsageTotals.SHAPE);
                        final List<UsageGroup> models =
                                members_.required("models", Shapes.list(UsageGroup.SHAPE));
                        final List<UsageGroup> agents =
                                members_.required("agents", Shapes.list(UsageGroup.SHAPE));
                        final List<UsageGroup> days =
                                members_.required("days", Shapes.list(UsageGroup.SHAPE));
                        final List<UsageGroup> hours =
                                members_.required("hours", Shapes.list(UsageGroup.SHAPE));
                        if (!members_.sound()
                                || state == null
                                || totals == null
                                || models == null
                                || agents == null
                                || days == null
                                || hours == null) {
                            return null;
                        }
                        return new Usage(state, totals, models, agents, days, hours);
                    });

    /** Refuses a missing member and copies the lists. */
    public Usage {
        Objects.requireNonNull(state, "state");
        Objects.requireNonNull(totals, "totals");
        models = List.copyOf(models);
        agents = List.copyOf(agents);
        days = List.copyOf(days);
        hours = List.copyOf(hours);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<Usage> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("state", this.state);
        document.put("totals", this.totals.toDocument());
        document.put("models", Shapes.each(this.models, each1 -> each1.toDocument()));
        document.put("agents", Shapes.each(this.agents, each1 -> each1.toDocument()));
        document.put("days", Shapes.each(this.days, each1 -> each1.toDocument()));
        document.put("hours", Shapes.each(this.hours, each1 -> each1.toDocument()));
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
                .totals(this.totals)
                .models(this.models)
                .agents(this.agents)
                .days(this.days)
                .hours(this.hours);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "Usage[state, totals, models, agents, days, hours]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String state;
        private @Nullable UsageTotals totals;
        private @Nullable List<UsageGroup> models;
        private @Nullable List<UsageGroup> agents;
        private @Nullable List<UsageGroup> days;
        private @Nullable List<UsageGroup> hours;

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
         * Sets totals.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder totals(final UsageTotals value) {
            this.totals = value;
            return this;
        }

        /**
         * Sets models.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder models(final List<UsageGroup> value) {
            this.models = value;
            return this;
        }

        /**
         * Sets agents.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder agents(final List<UsageGroup> value) {
            this.agents = value;
            return this;
        }

        /**
         * Sets days.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder days(final List<UsageGroup> value) {
            this.days = value;
            return this;
        }

        /**
         * Sets hours.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder hours(final List<UsageGroup> value) {
            this.hours = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public Usage build() {
            return new Usage(
                    Objects.requireNonNull(this.state, "state"),
                    Objects.requireNonNull(this.totals, "totals"),
                    Objects.requireNonNull(this.models, "models"),
                    Objects.requireNonNull(this.agents, "agents"),
                    Objects.requireNonNull(this.days, "days"),
                    Objects.requireNonNull(this.hours, "hours"));
        }
    }
}
