package org.fuin.porelo.contracts.daemon.taskcertificates;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The answer of SignFor.
 *
 * @param signature The member signature.
 * @param principal The member principal.
 */
public record SignForAnswer(String signature, String principal) implements WireRecord {

    /** How it is read. */
    public static final Shape<SignForAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String signature = members_.required("signature", Shapes.TEXT);
                        final String principal = members_.required("principal", Shapes.TEXT);
                        if (!members_.sound() || signature == null || principal == null) {
                            return null;
                        }
                        return new SignForAnswer(signature, principal);
                    });

    /** Refuses a missing member and copies the lists. */
    public SignForAnswer {
        Objects.requireNonNull(signature, "signature");
        Objects.requireNonNull(principal, "principal");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<SignForAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("signature", this.signature);
        document.put("principal", this.principal);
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
        return new Builder().signature(this.signature).principal(this.principal);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "SignForAnswer[signature, principal]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String signature;
        private @Nullable String principal;

        private Builder() {}

        /**
         * Sets signature.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder signature(final String value) {
            this.signature = value;
            return this;
        }

        /**
         * Sets principal.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder principal(final String value) {
            this.principal = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public SignForAnswer build() {
            return new SignForAnswer(
                    Objects.requireNonNull(this.signature, "signature"),
                    Objects.requireNonNull(this.principal, "principal"));
        }
    }
}
