package org.fuin.porelo.contracts.daemon.gate;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * A key the person's ssh-agent serves that can sign the merge.
 *
 * @param type The algorithm, as ssh names it.
 * @param fingerprint SHA256:... - the form ssh itself prints.
 * @param comment The key's comment, as the agent gives it; "" for none. Text for a person, never
 *     what a key is chosen by.
 * @param configured True for the one the person's git is configured to sign with.
 */
public record SigningKey(String type, String fingerprint, String comment, boolean configured)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<SigningKey> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String type = members_.required("type", Shapes.TEXT);
                        final String fingerprint = members_.required("fingerprint", Shapes.TEXT);
                        final String comment = members_.required("comment", Shapes.TEXT);
                        final Boolean configured = members_.required("configured", Shapes.TRUTH);
                        if (!members_.sound()
                                || type == null
                                || fingerprint == null
                                || comment == null
                                || configured == null) {
                            return null;
                        }
                        return new SigningKey(type, fingerprint, comment, configured);
                    });

    /** Refuses a missing member and copies the lists. */
    public SigningKey {
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(fingerprint, "fingerprint");
        Objects.requireNonNull(comment, "comment");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<SigningKey> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("type", this.type);
        document.put("fingerprint", this.fingerprint);
        document.put("comment", this.comment);
        document.put("configured", this.configured);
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
                .type(this.type)
                .fingerprint(this.fingerprint)
                .comment(this.comment)
                .configured(this.configured);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "SigningKey[type, fingerprint, comment, configured]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String type;
        private @Nullable String fingerprint;
        private @Nullable String comment;
        private @Nullable Boolean configured;

        private Builder() {}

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
         * Sets fingerprint.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder fingerprint(final String value) {
            this.fingerprint = value;
            return this;
        }

        /**
         * Sets comment.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder comment(final String value) {
            this.comment = value;
            return this;
        }

        /**
         * Sets configured.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder configured(final boolean value) {
            this.configured = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public SigningKey build() {
            return new SigningKey(
                    Objects.requireNonNull(this.type, "type"),
                    Objects.requireNonNull(this.fingerprint, "fingerprint"),
                    Objects.requireNonNull(this.comment, "comment"),
                    Objects.requireNonNull(this.configured, "configured"));
        }
    }
}
