package org.fuin.porelo.contracts.daemon.vault;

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
 * The answer of CredentialDeclare.
 *
 * @param record The record as it was or would be written.
 * @param storeCommand What to run ON THAT MACHINE to store the value, as ARGUMENTS rather than a
 *     string: a client runs it over ssh and should never have to split a command line it did not
 *     write. Empty when there is nothing to store.
 * @param storeStdin What that command needs on its standard input, in words: the secret alone, or
 *     "the private key file" for an ssh key, which cannot be typed.
 * @param replaced Whether this replaced the record of the same id. Declaring twice is not an error
 *     - a wizard run again must land in the same place - so this is how an interface says
 *     "updated".
 * @param recorded Whether anything was written. False for a dry run and for MISSING_VALUE.
 * @param outcome READY, MISSING_VALUE, ACCOUNT_DIFFERS ('identity' names the account the instance
 *     answered), COLLIDES (another record answers the same need: 'collidesWith'), ADAPTER_UNKNOWN,
 *     SERVICE_UNKNOWN, FUNCTION_UNKNOWN, INSTANCE_UNKNOWN (the adapter serves no instance at that
 *     address), KIND_REFUSED (the service does not take that kind), ID_INVALID, NO_VAULT,
 *     VAULT_LOCKED, EXPIRED or KEY_REFUSED. Read as a string. NO_VAULT is not MISSING_VALUE: there
 *     is nowhere to put anything yet, so 'porelo vault init' comes first. KEY_REFUSED means the
 *     host turned this key, or the instance this token, away.
 * @param collidesWith The id of the record this one collides with, for COLLIDES.
 * @param identity Who the instance says the credential acts as - "Hi fuinorg/utils4j!" for an ssh
 *     key, a login for a token - or what it refused with; "" when nothing could be asked.
 * @param detail One sentence for a person.
 */
public record CredentialDeclareAnswer(
        CredentialRecord record,
        List<String> storeCommand,
        String storeStdin,
        boolean replaced,
        boolean recorded,
        String outcome,
        @Nullable String collidesWith,
        String identity,
        String detail)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<CredentialDeclareAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final CredentialRecord record =
                                members_.required("record", CredentialRecord.SHAPE);
                        final List<String> storeCommand =
                                members_.required("storeCommand", Shapes.list(Shapes.TEXT));
                        final String storeStdin = members_.required("storeStdin", Shapes.TEXT);
                        final Boolean replaced = members_.required("replaced", Shapes.TRUTH);
                        final Boolean recorded = members_.required("recorded", Shapes.TRUTH);
                        final String outcome = members_.required("outcome", Shapes.TEXT);
                        final String collidesWith = members_.optional("collidesWith", Shapes.TEXT);
                        final String identity = members_.required("identity", Shapes.TEXT);
                        final String detail = members_.required("detail", Shapes.TEXT);
                        if (!members_.sound()
                                || record == null
                                || storeCommand == null
                                || storeStdin == null
                                || replaced == null
                                || recorded == null
                                || outcome == null
                                || identity == null
                                || detail == null) {
                            return null;
                        }
                        return new CredentialDeclareAnswer(
                                record,
                                storeCommand,
                                storeStdin,
                                replaced,
                                recorded,
                                outcome,
                                collidesWith,
                                identity,
                                detail);
                    });

    /** Refuses a missing member and copies the lists. */
    public CredentialDeclareAnswer {
        Objects.requireNonNull(record, "record");
        storeCommand = List.copyOf(storeCommand);
        Objects.requireNonNull(storeStdin, "storeStdin");
        Objects.requireNonNull(outcome, "outcome");
        Objects.requireNonNull(identity, "identity");
        Objects.requireNonNull(detail, "detail");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<CredentialDeclareAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("record", this.record.toDocument());
        document.put("storeCommand", this.storeCommand);
        document.put("storeStdin", this.storeStdin);
        document.put("replaced", this.replaced);
        document.put("recorded", this.recorded);
        document.put("outcome", this.outcome);
        if (this.collidesWith != null) {
            document.put("collidesWith", this.collidesWith);
        }
        document.put("identity", this.identity);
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
                .record(this.record)
                .storeCommand(this.storeCommand)
                .storeStdin(this.storeStdin)
                .replaced(this.replaced)
                .recorded(this.recorded)
                .outcome(this.outcome)
                .collidesWith(this.collidesWith)
                .identity(this.identity)
                .detail(this.detail);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "CredentialDeclareAnswer[record, storeCommand, storeStdin, replaced, recorded,"
                   + " outcome, collidesWith, identity, detail]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable CredentialRecord record;
        private @Nullable List<String> storeCommand;
        private @Nullable String storeStdin;
        private @Nullable Boolean replaced;
        private @Nullable Boolean recorded;
        private @Nullable String outcome;
        private @Nullable String collidesWith;
        private @Nullable String identity;
        private @Nullable String detail;

        private Builder() {}

        /**
         * Sets record.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder record(final CredentialRecord value) {
            this.record = value;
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
         * Sets replaced.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder replaced(final boolean value) {
            this.replaced = value;
            return this;
        }

        /**
         * Sets recorded.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder recorded(final boolean value) {
            this.recorded = value;
            return this;
        }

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
         * Sets collidesWith.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder collidesWith(final @Nullable String value) {
            this.collidesWith = value;
            return this;
        }

        /**
         * Sets identity.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder identity(final String value) {
            this.identity = value;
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
        public CredentialDeclareAnswer build() {
            return new CredentialDeclareAnswer(
                    Objects.requireNonNull(this.record, "record"),
                    Objects.requireNonNull(this.storeCommand, "storeCommand"),
                    Objects.requireNonNull(this.storeStdin, "storeStdin"),
                    Objects.requireNonNull(this.replaced, "replaced"),
                    Objects.requireNonNull(this.recorded, "recorded"),
                    Objects.requireNonNull(this.outcome, "outcome"),
                    this.collidesWith,
                    Objects.requireNonNull(this.identity, "identity"),
                    Objects.requireNonNull(this.detail, "detail"));
        }
    }
}
