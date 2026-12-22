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
 * The answer of CredentialForget.
 *
 * @param forgotten Whether a record was there to forget.
 * @param leftBehind What still holds a value, so an interface can offer the second step rather than
 *     implying the secret is gone. "" when nothing does.
 */
public record CredentialForgetAnswer(boolean forgotten, String leftBehind) implements WireRecord {

    /** How it is read. */
    public static final Shape<CredentialForgetAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Boolean forgotten = members_.required("forgotten", Shapes.TRUTH);
                        final String leftBehind = members_.required("leftBehind", Shapes.TEXT);
                        if (!members_.sound() || forgotten == null || leftBehind == null) {
                            return null;
                        }
                        return new CredentialForgetAnswer(forgotten, leftBehind);
                    });

    /** Refuses a missing member and copies the lists. */
    public CredentialForgetAnswer {
        Objects.requireNonNull(leftBehind, "leftBehind");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<CredentialForgetAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("forgotten", this.forgotten);
        document.put("leftBehind", this.leftBehind);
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
        return new Builder().forgotten(this.forgotten).leftBehind(this.leftBehind);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "CredentialForgetAnswer[forgotten, leftBehind]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable Boolean forgotten;
        private @Nullable String leftBehind;

        private Builder() {}

        /**
         * Sets forgotten.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder forgotten(final boolean value) {
            this.forgotten = value;
            return this;
        }

        /**
         * Sets leftBehind.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder leftBehind(final String value) {
            this.leftBehind = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public CredentialForgetAnswer build() {
            return new CredentialForgetAnswer(
                    Objects.requireNonNull(this.forgotten, "forgotten"),
                    Objects.requireNonNull(this.leftBehind, "leftBehind"));
        }
    }
}
