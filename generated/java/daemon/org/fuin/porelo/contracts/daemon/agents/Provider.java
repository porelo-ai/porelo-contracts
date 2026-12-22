package org.fuin.porelo.contracts.daemon.agents;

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
 * One model provider of this machine.
 *
 * @param name Short name, as an agent names it and as 'vault put' takes it.
 * @param label Human-readable label.
 * @param upstream Where requests are forwarded to.
 * @param dialects Wire formats it serves, the provider's own first.
 * @param authenticated Whether the vault holds a credential for it. MEANINGLESS unless 'readable' -
 *     render it only beside that.
 * @param credentialType The kind stored: "api-key", "oauth", or "" when none is stored or none was
 *     recorded.
 * @param credentialName The name a credential for this provider is stored under. Usually the
 *     provider's own name - but a vault written before credentials were keyed by provider answers
 *     under the AGENT's name, and that key stays in use so upgrading does not stop anyone
 *     authenticating. Computed here because a client cannot: intersecting "providers" with "stored
 *     names" reports a missing credential for precisely the vault that has one, since the fallback
 *     key is invisible from outside.
 * @param storeCommand The exact line to run at the machine to store one, ready to render verbatim.
 *     Always with the provider's name, even when 'credentialName' is still an agent's: that is
 *     where it belongs, and a task finds it there first. A subscription token rather than an API
 *     key needs '--type oauth' on the end - they go in different headers, and sending one as the
 *     other fails as an authentication error that looks like a wrong key.
 */
public record Provider(
        String name,
        String label,
        String upstream,
        List<String> dialects,
        boolean authenticated,
        String credentialType,
        String credentialName,
        String storeCommand)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<Provider> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String name = members_.required("name", Shapes.TEXT);
                        final String label = members_.required("label", Shapes.TEXT);
                        final String upstream = members_.required("upstream", Shapes.TEXT);
                        final List<String> dialects =
                                members_.required("dialects", Shapes.list(Shapes.TEXT));
                        final Boolean authenticated =
                                members_.required("authenticated", Shapes.TRUTH);
                        final String credentialType =
                                members_.required("credentialType", Shapes.TEXT);
                        final String credentialName =
                                members_.required("credentialName", Shapes.TEXT);
                        final String storeCommand = members_.required("storeCommand", Shapes.TEXT);
                        if (!members_.sound()
                                || name == null
                                || label == null
                                || upstream == null
                                || dialects == null
                                || authenticated == null
                                || credentialType == null
                                || credentialName == null
                                || storeCommand == null) {
                            return null;
                        }
                        return new Provider(
                                name,
                                label,
                                upstream,
                                dialects,
                                authenticated,
                                credentialType,
                                credentialName,
                                storeCommand);
                    });

    /** Refuses a missing member and copies the lists. */
    public Provider {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(label, "label");
        Objects.requireNonNull(upstream, "upstream");
        dialects = List.copyOf(dialects);
        Objects.requireNonNull(credentialType, "credentialType");
        Objects.requireNonNull(credentialName, "credentialName");
        Objects.requireNonNull(storeCommand, "storeCommand");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<Provider> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("name", this.name);
        document.put("label", this.label);
        document.put("upstream", this.upstream);
        document.put("dialects", this.dialects);
        document.put("authenticated", this.authenticated);
        document.put("credentialType", this.credentialType);
        document.put("credentialName", this.credentialName);
        document.put("storeCommand", this.storeCommand);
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
                .label(this.label)
                .upstream(this.upstream)
                .dialects(this.dialects)
                .authenticated(this.authenticated)
                .credentialType(this.credentialType)
                .credentialName(this.credentialName)
                .storeCommand(this.storeCommand);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "Provider[name, label, upstream, dialects, authenticated, credentialType,"
                   + " credentialName, storeCommand]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String name;
        private @Nullable String label;
        private @Nullable String upstream;
        private @Nullable List<String> dialects;
        private @Nullable Boolean authenticated;
        private @Nullable String credentialType;
        private @Nullable String credentialName;
        private @Nullable String storeCommand;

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
         * Sets label.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder label(final String value) {
            this.label = value;
            return this;
        }

        /**
         * Sets upstream.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder upstream(final String value) {
            this.upstream = value;
            return this;
        }

        /**
         * Sets dialects.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder dialects(final List<String> value) {
            this.dialects = value;
            return this;
        }

        /**
         * Sets authenticated.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder authenticated(final boolean value) {
            this.authenticated = value;
            return this;
        }

        /**
         * Sets credentialType.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder credentialType(final String value) {
            this.credentialType = value;
            return this;
        }

        /**
         * Sets credentialName.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder credentialName(final String value) {
            this.credentialName = value;
            return this;
        }

        /**
         * Sets storeCommand.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder storeCommand(final String value) {
            this.storeCommand = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public Provider build() {
            return new Provider(
                    Objects.requireNonNull(this.name, "name"),
                    Objects.requireNonNull(this.label, "label"),
                    Objects.requireNonNull(this.upstream, "upstream"),
                    Objects.requireNonNull(this.dialects, "dialects"),
                    Objects.requireNonNull(this.authenticated, "authenticated"),
                    Objects.requireNonNull(this.credentialType, "credentialType"),
                    Objects.requireNonNull(this.credentialName, "credentialName"),
                    Objects.requireNonNull(this.storeCommand, "storeCommand"));
        }
    }
}
