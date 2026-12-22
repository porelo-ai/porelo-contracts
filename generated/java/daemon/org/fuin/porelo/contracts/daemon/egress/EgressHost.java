package org.fuin.porelo.contracts.daemon.egress;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * A host a task may reach, and who granted it.
 *
 * @param host The member host.
 * @param origin "agent &lt;name&gt;", "provider &lt;name&gt;", "set &lt;name&gt;", "project",
 *     "upstream", or, with a repository's own settings's step (2), "porelo.yml of
 *     &lt;repository&gt;" and "the local override". The first grant wins, so a host in both a set
 *     and an agent's list is reported as the agent's.
 */
public record EgressHost(String host, String origin) implements WireRecord {

    /** How it is read. */
    public static final Shape<EgressHost> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String host = members_.required("host", Shapes.TEXT);
                        final String origin = members_.required("origin", Shapes.TEXT);
                        if (!members_.sound() || host == null || origin == null) {
                            return null;
                        }
                        return new EgressHost(host, origin);
                    });

    /** Refuses a missing member and copies the lists. */
    public EgressHost {
        Objects.requireNonNull(host, "host");
        Objects.requireNonNull(origin, "origin");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<EgressHost> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("host", this.host);
        document.put("origin", this.origin);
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
        return new Builder().host(this.host).origin(this.origin);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "EgressHost[host, origin]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String host;
        private @Nullable String origin;

        private Builder() {}

        /**
         * Sets host.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder host(final String value) {
            this.host = value;
            return this;
        }

        /**
         * Sets origin.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder origin(final String value) {
            this.origin = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public EgressHost build() {
            return new EgressHost(
                    Objects.requireNonNull(this.host, "host"),
                    Objects.requireNonNull(this.origin, "origin"));
        }
    }
}
