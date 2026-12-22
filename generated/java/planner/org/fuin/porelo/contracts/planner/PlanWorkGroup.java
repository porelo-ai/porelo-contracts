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
 * One group of the run's work, as the plan places it.
 *
 * @param group The plan's name of the group, `&lt;story&gt;:&lt;issue&gt;` for an issue of the
 *     run's story.
 * @param lane The lane the group runs in, the agent responsible for its repository, else the
 *     repository.
 * @param subAgents The names of the group's sub-agents, as the order kept them.
 * @param reason Why the group waits, as `HeldGroup.reason`; absent for a group placed to start or
 *     at work.
 * @param reasonText The reason in words, present with `reason`.
 */
public record PlanWorkGroup(
        String group,
        String lane,
        List<String> subAgents,
        @Nullable String reason,
        @Nullable String reasonText)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<PlanWorkGroup> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String group = members_.required("group", Shapes.TEXT);
                        final String lane = members_.required("lane", Shapes.TEXT);
                        final List<String> subAgents =
                                members_.required("subAgents", Shapes.list(Shapes.TEXT));
                        final String reason = members_.optional("reason", Shapes.TEXT);
                        final String reasonText = members_.optional("reasonText", Shapes.TEXT);
                        if (!members_.sound()
                                || group == null
                                || lane == null
                                || subAgents == null) {
                            return null;
                        }
                        return new PlanWorkGroup(group, lane, subAgents, reason, reasonText);
                    });

    /** Refuses a missing member and copies the lists. */
    public PlanWorkGroup {
        Objects.requireNonNull(group, "group");
        Objects.requireNonNull(lane, "lane");
        subAgents = List.copyOf(subAgents);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PlanWorkGroup> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("group", this.group);
        document.put("lane", this.lane);
        document.put("subAgents", this.subAgents);
        if (this.reason != null) {
            document.put("reason", this.reason);
        }
        if (this.reasonText != null) {
            document.put("reasonText", this.reasonText);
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
                .group(this.group)
                .lane(this.lane)
                .subAgents(this.subAgents)
                .reason(this.reason)
                .reasonText(this.reasonText);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PlanWorkGroup[group, lane, subAgents, reason, reasonText]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String group;
        private @Nullable String lane;
        private @Nullable List<String> subAgents;
        private @Nullable String reason;
        private @Nullable String reasonText;

        private Builder() {}

        /**
         * Sets group.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder group(final String value) {
            this.group = value;
            return this;
        }

        /**
         * Sets lane.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder lane(final String value) {
            this.lane = value;
            return this;
        }

        /**
         * Sets subAgents.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder subAgents(final List<String> value) {
            this.subAgents = value;
            return this;
        }

        /**
         * Sets reason.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder reason(final @Nullable String value) {
            this.reason = value;
            return this;
        }

        /**
         * Sets reasonText.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder reasonText(final @Nullable String value) {
            this.reasonText = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PlanWorkGroup build() {
            return new PlanWorkGroup(
                    Objects.requireNonNull(this.group, "group"),
                    Objects.requireNonNull(this.lane, "lane"),
                    Objects.requireNonNull(this.subAgents, "subAgents"),
                    this.reason,
                    this.reasonText);
        }
    }
}
