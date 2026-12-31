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
 * The answer of ImportCredential.
 *
 * @param outcome IMPORTED, SIGN_IN_INSTEAD, NO_SUCH_AGENT, NO_CONFIG_DIRECTORY, NOTHING_TO_IMPORT,
 *     VAULT_LOCKED, WRONG_PROVIDER or FAILED. SIGN_IN_INSTEAD stores nothing: the agent holds a
 *     sign-in that ends, such as a subscription's, not an API key. A copy of it cannot be renewed,
 *     so the person signs in for Porelo instead; 'detail' names the way that works on this machine,
 *     or says that no installed agent signs in to that provider. NOTHING_TO_IMPORT is the ordinary
 *     case rather than a fault: the agent is installed and nobody has logged in with it here yet.
 *     VAULT_LOCKED is not a missing credential and must not be shown as one - it is "we cannot tell
 *     you until you unlock it at the machine". WRONG_PROVIDER stores nothing: this agent cannot
 *     drive that provider, or its answer named another or none.
 * @param name The vault key it was stored under. "" when nothing was stored.
 * @param type The kind, as the agent recorded it. "" when nothing was stored.
 * @param length How many characters arrived, so somebody can see that it worked without seeing what
 *     worked. Never the value. 0 when nothing was stored.
 * @param source The file it was read from, on the daemon's machine. "" when nothing was stored.
 * @param detail Why it failed, how to sign in with SIGN_IN_INSTEAD, or a warning about what was
 *     stored - a credential that looks like a placeholder, or one a task will refuse. "" when there
 *     is nothing to say.
 */
public record ImportCredentialAnswer(
        String outcome, String name, String type, long length, String source, String detail)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<ImportCredentialAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String outcome = members_.required("outcome", Shapes.TEXT);
                        final String name = members_.required("name", Shapes.TEXT);
                        final String type = members_.required("type", Shapes.TEXT);
                        final Long length = members_.required("length", Shapes.WHOLE);
                        final String source = members_.required("source", Shapes.TEXT);
                        final String detail = members_.required("detail", Shapes.TEXT);
                        if (!members_.sound()
                                || outcome == null
                                || name == null
                                || type == null
                                || length == null
                                || source == null
                                || detail == null) {
                            return null;
                        }
                        return new ImportCredentialAnswer(
                                outcome, name, type, length, source, detail);
                    });

    /** Refuses a missing member and copies the lists. */
    public ImportCredentialAnswer {
        Objects.requireNonNull(outcome, "outcome");
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(source, "source");
        Objects.requireNonNull(detail, "detail");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ImportCredentialAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("outcome", this.outcome);
        document.put("name", this.name);
        document.put("type", this.type);
        document.put("length", this.length);
        document.put("source", this.source);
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
                .name(this.name)
                .type(this.type)
                .length(this.length)
                .source(this.source)
                .detail(this.detail);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ImportCredentialAnswer[outcome, name, type, length, source, detail]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String outcome;
        private @Nullable String name;
        private @Nullable String type;
        private @Nullable Long length;
        private @Nullable String source;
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
         * Sets type.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder type(final String value) {
            this.type = value;
            return this;
        }

        /**
         * Sets length.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder length(final long value) {
            this.length = value;
            return this;
        }

        /**
         * Sets source.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder source(final String value) {
            this.source = value;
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
        public ImportCredentialAnswer build() {
            return new ImportCredentialAnswer(
                    Objects.requireNonNull(this.outcome, "outcome"),
                    Objects.requireNonNull(this.name, "name"),
                    Objects.requireNonNull(this.type, "type"),
                    Objects.requireNonNull(this.length, "length"),
                    Objects.requireNonNull(this.source, "source"),
                    Objects.requireNonNull(this.detail, "detail"));
        }
    }
}
