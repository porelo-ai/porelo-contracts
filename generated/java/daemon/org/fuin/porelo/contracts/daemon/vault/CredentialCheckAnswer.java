package org.fuin.porelo.contracts.daemon.vault;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.fuin.porelo.contracts.daemon.common.CredentialInstance;
import org.jspecify.annotations.Nullable;

/**
 * The answer of CredentialCheck.
 *
 * @param outcome READY, NO_CREDENTIAL, COLLIDES (two records answer the need equally:
 *     'collidesWith'), VAULT_LOCKED, MISSING_VALUE, EXPIRED, FIELDS_CHANGED (the record was changed
 *     after its secret was stored), CREDENTIAL_ENDED (a token a sign-in granted ended and cannot be
 *     renewed: sign in again), CREDENTIAL_UNAVAILABLE (a renewal could not be made now: try again),
 *     NOT_NEEDED, INSTANCE_UNKNOWN or INSTANCE_AMBIGUOUS ('detail' names both). Read as a string.
 *     NOT_NEEDED is a local path: nothing authenticates, and offering to store something would
 *     waste somebody's afternoon. MISSING_VALUE means a record exists and its value does not.
 * @param record The record that would be used.
 * @param instance The instance the need maps to, also for NO_CREDENTIAL; absent for
 *     INSTANCE_UNKNOWN, INSTANCE_AMBIGUOUS and NOT_NEEDED.
 * @param collidesWith The member collidesWith.
 * @param storeCommand What to run on that machine to fix it, as arguments. Empty when nothing would
 *     help.
 * @param storeStdin What that command needs on its standard input, or "". See CredentialDeclare.
 * @param detail One sentence for a person.
 */
public record CredentialCheckAnswer(
        String outcome,
        @Nullable CredentialRecord record,
        @Nullable CredentialInstance instance,
        List<String> collidesWith,
        List<String> storeCommand,
        String storeStdin,
        String detail)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<CredentialCheckAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String outcome = members_.required("outcome", Shapes.TEXT);
                        final CredentialRecord record =
                                members_.optional("record", CredentialRecord.SHAPE);
                        final CredentialInstance instance =
                                members_.optional("instance", CredentialInstance.SHAPE);
                        final List<String> collidesWith =
                                members_.required("collidesWith", Shapes.list(Shapes.TEXT));
                        final List<String> storeCommand =
                                members_.required("storeCommand", Shapes.list(Shapes.TEXT));
                        final String storeStdin = members_.required("storeStdin", Shapes.TEXT);
                        final String detail = members_.required("detail", Shapes.TEXT);
                        if (!members_.sound()
                                || outcome == null
                                || collidesWith == null
                                || storeCommand == null
                                || storeStdin == null
                                || detail == null) {
                            return null;
                        }
                        return new CredentialCheckAnswer(
                                outcome,
                                record,
                                instance,
                                collidesWith,
                                storeCommand,
                                storeStdin,
                                detail);
                    });

    /** Refuses a missing member and copies the lists. */
    public CredentialCheckAnswer {
        Objects.requireNonNull(outcome, "outcome");
        collidesWith = List.copyOf(collidesWith);
        storeCommand = List.copyOf(storeCommand);
        Objects.requireNonNull(storeStdin, "storeStdin");
        Objects.requireNonNull(detail, "detail");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<CredentialCheckAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("outcome", this.outcome);
        if (this.record != null) {
            document.put("record", this.record.toDocument());
        }
        if (this.instance != null) {
            document.put("instance", this.instance.toDocument());
        }
        document.put("collidesWith", this.collidesWith);
        document.put("storeCommand", this.storeCommand);
        document.put("storeStdin", this.storeStdin);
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
                .record(this.record)
                .instance(this.instance)
                .collidesWith(this.collidesWith)
                .storeCommand(this.storeCommand)
                .storeStdin(this.storeStdin)
                .detail(this.detail);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "CredentialCheckAnswer[outcome, record, instance, collidesWith, storeCommand,"
                   + " storeStdin, detail]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String outcome;
        private @Nullable CredentialRecord record;
        private @Nullable CredentialInstance instance;
        private @Nullable List<String> collidesWith;
        private @Nullable List<String> storeCommand;
        private @Nullable String storeStdin;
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
         * Sets record.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder record(final @Nullable CredentialRecord value) {
            this.record = value;
            return this;
        }

        /**
         * Sets instance.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder instance(final @Nullable CredentialInstance value) {
            this.instance = value;
            return this;
        }

        /**
         * Sets collidesWith.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder collidesWith(final List<String> value) {
            this.collidesWith = value;
            return this;
        }

        /**
         * Sets storeCommand.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder storeCommand(final List<String> value) {
            this.storeCommand = value;
            return this;
        }

        /**
         * Sets storeStdin.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder storeStdin(final String value) {
            this.storeStdin = value;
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
        public CredentialCheckAnswer build() {
            return new CredentialCheckAnswer(
                    Objects.requireNonNull(this.outcome, "outcome"),
                    this.record,
                    this.instance,
                    Objects.requireNonNull(this.collidesWith, "collidesWith"),
                    Objects.requireNonNull(this.storeCommand, "storeCommand"),
                    Objects.requireNonNull(this.storeStdin, "storeStdin"),
                    Objects.requireNonNull(this.detail, "detail"));
        }
    }
}
