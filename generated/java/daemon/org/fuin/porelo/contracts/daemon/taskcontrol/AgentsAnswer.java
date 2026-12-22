package org.fuin.porelo.contracts.daemon.taskcontrol;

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
 * The answer of Agents.
 *
 * @param agents One entry per agent NAME, never two: they are held by name, so a name appears once
 *     whatever is installed. A second binary claiming a name already taken does not appear here at
 *     all - it lands in 'failures'.
 * @param failures Binaries that are installed and could not be asked what they are, by file name.
 *     An agent that fails to describe itself is unusable, and leaving it out would read as not
 *     installed. A name collision is NOT here: nothing is broken in that case, one copy runs.
 * @param shadowed Binaries that are installed and never run. Two causes, one consequence: an
 *     earlier location holds the same file name, or another binary claimed the same declared name
 *     first. Neither has an Agent entry to carry a flag, which is why this is a list rather than a
 *     field on one.
 */
public record AgentsAnswer(
        List<Agent> agents, Map<String, String> failures, List<ShadowedAgent> shadowed)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<AgentsAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<Agent> agents =
                                members_.required("agents", Shapes.list(Agent.SHAPE));
                        final Map<String, String> failures =
                                members_.required("failures", Shapes.map(Shapes.TEXT));
                        final List<ShadowedAgent> shadowed =
                                members_.required("shadowed", Shapes.list(ShadowedAgent.SHAPE));
                        if (!members_.sound()
                                || agents == null
                                || failures == null
                                || shadowed == null) {
                            return null;
                        }
                        return new AgentsAnswer(agents, failures, shadowed);
                    });

    /** Refuses a missing member and copies the lists. */
    public AgentsAnswer {
        agents = List.copyOf(agents);
        failures = Shapes.copy(failures);
        shadowed = List.copyOf(shadowed);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<AgentsAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("agents", Shapes.each(this.agents, each1 -> each1.toDocument()));
        document.put("failures", this.failures);
        document.put("shadowed", Shapes.each(this.shadowed, each1 -> each1.toDocument()));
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
        return new Builder().agents(this.agents).failures(this.failures).shadowed(this.shadowed);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "AgentsAnswer[agents, failures, shadowed]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<Agent> agents;
        private @Nullable Map<String, String> failures;
        private @Nullable List<ShadowedAgent> shadowed;

        private Builder() {}

        /**
         * Sets agents.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder agents(final List<Agent> value) {
            this.agents = value;
            return this;
        }

        /**
         * Sets failures.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder failures(final Map<String, String> value) {
            this.failures = value;
            return this;
        }

        /**
         * Sets shadowed.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder shadowed(final List<ShadowedAgent> value) {
            this.shadowed = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public AgentsAnswer build() {
            return new AgentsAnswer(
                    Objects.requireNonNull(this.agents, "agents"),
                    Objects.requireNonNull(this.failures, "failures"),
                    Objects.requireNonNull(this.shadowed, "shadowed"));
        }
    }
}
