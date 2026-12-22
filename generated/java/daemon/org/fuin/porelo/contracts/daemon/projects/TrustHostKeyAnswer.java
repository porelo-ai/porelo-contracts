package org.fuin.porelo.contracts.daemon.projects;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The answer of TrustHostKey.
 *
 * @param recorded The member recorded.
 * @param type The member type.
 * @param fingerprint The member fingerprint.
 * @param detail The member detail.
 */
public record TrustHostKeyAnswer(boolean recorded, String type, String fingerprint, String detail)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<TrustHostKeyAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Boolean recorded = members_.required("recorded", Shapes.TRUTH);
                        final String type = members_.required("type", Shapes.TEXT);
                        final String fingerprint = members_.required("fingerprint", Shapes.TEXT);
                        final String detail = members_.required("detail", Shapes.TEXT);
                        if (!members_.sound()
                                || recorded == null
                                || type == null
                                || fingerprint == null
                                || detail == null) {
                            return null;
                        }
                        return new TrustHostKeyAnswer(recorded, type, fingerprint, detail);
                    });

    /** Refuses a missing member and copies the lists. */
    public TrustHostKeyAnswer {
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(fingerprint, "fingerprint");
        Objects.requireNonNull(detail, "detail");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<TrustHostKeyAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("recorded", this.recorded);
        document.put("type", this.type);
        document.put("fingerprint", this.fingerprint);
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
                .recorded(this.recorded)
                .type(this.type)
                .fingerprint(this.fingerprint)
                .detail(this.detail);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "TrustHostKeyAnswer[recorded, type, fingerprint, detail]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable Boolean recorded;
        private @Nullable String type;
        private @Nullable String fingerprint;
        private @Nullable String detail;

        private Builder() {}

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
        public TrustHostKeyAnswer build() {
            return new TrustHostKeyAnswer(
                    Objects.requireNonNull(this.recorded, "recorded"),
                    Objects.requireNonNull(this.type, "type"),
                    Objects.requireNonNull(this.fingerprint, "fingerprint"),
                    Objects.requireNonNull(this.detail, "detail"));
        }
    }
}
