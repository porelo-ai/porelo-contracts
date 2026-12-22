package org.fuin.porelo.contracts.daemon.taskcontrol;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * An agent's usage limit, reached for one of the account's credentials with a provider. agent and
 * provider are their names; since is when an answer first said so, until when the provider said it
 * resets, both ISO-8601 UTC. until is absent where the provider named no time (a spent paid balance
 * among them): the entry then ends after a fixed hour, and the next answer that is still limited
 * records it again. Cleared by a positive answer of the same agent, provider, credential and model.
 *
 * @param agent The member agent.
 * @param provider The member provider.
 * @param since The member since.
 * @param until The member until.
 */
public record UsageLimit(String agent, String provider, String since, @Nullable String until)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<UsageLimit> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String agent = members_.required("agent", Shapes.TEXT);
                        final String provider = members_.required("provider", Shapes.TEXT);
                        final String since = members_.required("since", Shapes.TEXT);
                        final String until = members_.optional("until", Shapes.TEXT);
                        if (!members_.sound()
                                || agent == null
                                || provider == null
                                || since == null) {
                            return null;
                        }
                        return new UsageLimit(agent, provider, since, until);
                    });

    /** Refuses a missing member and copies the lists. */
    public UsageLimit {
        Objects.requireNonNull(agent, "agent");
        Objects.requireNonNull(provider, "provider");
        Objects.requireNonNull(since, "since");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<UsageLimit> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("agent", this.agent);
        document.put("provider", this.provider);
        document.put("since", this.since);
        if (this.until != null) {
            document.put("until", this.until);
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
                .agent(this.agent)
                .provider(this.provider)
                .since(this.since)
                .until(this.until);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "UsageLimit[agent, provider, since, until]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String agent;
        private @Nullable String provider;
        private @Nullable String since;
        private @Nullable String until;

        private Builder() {}

        /**
         * Sets agent.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder agent(final String value) {
            this.agent = value;
            return this;
        }

        /**
         * Sets provider.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder provider(final String value) {
            this.provider = value;
            return this;
        }

        /**
         * Sets since.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder since(final String value) {
            this.since = value;
            return this;
        }

        /**
         * Sets until.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder until(final @Nullable String value) {
            this.until = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public UsageLimit build() {
            return new UsageLimit(
                    Objects.requireNonNull(this.agent, "agent"),
                    Objects.requireNonNull(this.provider, "provider"),
                    Objects.requireNonNull(this.since, "since"),
                    this.until);
        }
    }
}
