package org.fuin.porelo.contracts.daemon.vault;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The answer of SealCredential.
 *
 * @param outcome SEALED, SIGN_IN_INSTEAD, NO_SUCH_ENTRY, RESERVED (a name Porelo keeps for itself,
 *     such as a task's entry or a host's identity, which Credentials never lists and nothing
 *     carries), VAULT_LOCKED, BAD_KEY (not a 32-byte X25519 public key) or TOO_LARGE (sealed, more
 *     than 1 MiB, which no receiver opens). For what an agent holds also, as ImportCredential
 *     answers them: NO_SUCH_AGENT, NO_CONFIG_DIRECTORY, NOTHING_TO_IMPORT (the agent holds nothing
 *     here; the ordinary case, not a fault), WRONG_PROVIDER or FAILED; FAILED too when both name
 *     and agent or provider are given. Never VAULT_LOCKED for what an agent holds. SIGN_IN_INSTEAD
 *     seals nothing: what the agent holds, or the stored entry named, is a sign-in that ends, such
 *     as a subscription's, not an API key. The person signs in on the machine it was meant for
 *     instead, as 'detail' says.
 * @param sealed The sealed entry, base64. "" unless SEALED.
 * @param name The entry's name, as it is to be stored there: for an agent's API key the vault key
 *     ImportCredential would store it under. "" for one that was not read; once read, named even
 *     when the seal then fails (BAD_KEY, TOO_LARGE). With SIGN_IN_INSTEAD the name given, "" for an
 *     agent's own sign-in.
 * @param kind The entry's kind, "" for none; ReceiveCredential needs it back unchanged.
 * @param detail Why it was not sealed. "" when sealed. Never the value.
 */
public record SealCredentialAnswer(
        String outcome, String sealed, String name, String kind, String detail)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<SealCredentialAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String outcome = members_.required("outcome", Shapes.TEXT);
                        final String sealed = members_.required("sealed", Shapes.TEXT);
                        final String name = members_.required("name", Shapes.TEXT);
                        final String kind = members_.required("kind", Shapes.TEXT);
                        final String detail = members_.required("detail", Shapes.TEXT);
                        if (!members_.sound()
                                || outcome == null
                                || sealed == null
                                || name == null
                                || kind == null
                                || detail == null) {
                            return null;
                        }
                        return new SealCredentialAnswer(outcome, sealed, name, kind, detail);
                    });

    /** Refuses a missing member and copies the lists. */
    public SealCredentialAnswer {
        Objects.requireNonNull(outcome, "outcome");
        Objects.requireNonNull(sealed, "sealed");
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(kind, "kind");
        Objects.requireNonNull(detail, "detail");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<SealCredentialAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("outcome", this.outcome);
        document.put("sealed", this.sealed);
        document.put("name", this.name);
        document.put("kind", this.kind);
        document.put("detail", this.detail);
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
                .outcome(this.outcome)
                .sealed(this.sealed)
                .name(this.name)
                .kind(this.kind)
                .detail(this.detail);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "SealCredentialAnswer[outcome, sealed, name, kind, detail]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String outcome;
        private @Nullable String sealed;
        private @Nullable String name;
        private @Nullable String kind;
        private @Nullable String detail;

        private Builder() {}

        /**
         * Sets outcome.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder outcome(final String value) {
            this.outcome = value;
            return this;
        }

        /**
         * Sets sealed.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder sealed(final String value) {
            this.sealed = value;
            return this;
        }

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
         * Sets detail.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder detail(final String value) {
            this.detail = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public SealCredentialAnswer build() {
            return new SealCredentialAnswer(
                    Objects.requireNonNull(this.outcome, "outcome"),
                    Objects.requireNonNull(this.sealed, "sealed"),
                    Objects.requireNonNull(this.name, "name"),
                    Objects.requireNonNull(this.kind, "kind"),
                    Objects.requireNonNull(this.detail, "detail"));
        }
    }
}
