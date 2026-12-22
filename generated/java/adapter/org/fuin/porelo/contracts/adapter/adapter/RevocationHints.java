package org.fuin.porelo.contracts.adapter.adapter;

import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * Where a person revokes a token this adapter's forge issued: a phrase chosen by the client id's
 * prefix, and one for any other client id. At least one of the two is given.
 *
 * @param byClientPrefix The member byClientPrefix.
 * @param default_ The member default.
 */
public record RevocationHints(
        @Nullable Map<String, String> byClientPrefix, @Nullable String default_)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<RevocationHints> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Map<String, String> byClientPrefix =
                                members_.optional("byClientPrefix", Shapes.map(Shapes.TEXT));
                        final String default_ = members_.optional("default", Shapes.TEXT);
                        if (!members_.sound()) {
                            return null;
                        }
                        return new RevocationHints(byClientPrefix, default_);
                    });

    /** Refuses a missing member and copies the lists. */
    public RevocationHints {
        byClientPrefix = byClientPrefix == null ? null : Shapes.copy(byClientPrefix);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<RevocationHints> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        if (this.byClientPrefix != null) {
            document.put("byClientPrefix", this.byClientPrefix);
        }
        if (this.default_ != null) {
            document.put("default", this.default_);
        }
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
        return new Builder().byClientPrefix(this.byClientPrefix).default_(this.default_);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "RevocationHints[byClientPrefix, default_]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable Map<String, String> byClientPrefix;
        private @Nullable String default_;

        private Builder() {}

        /**
         * Sets byClientPrefix.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder byClientPrefix(final @Nullable Map<String, String> value) {
            this.byClientPrefix = value;
            return this;
        }

        /**
         * Sets default_.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder default_(final @Nullable String value) {
            this.default_ = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public RevocationHints build() {
            return new RevocationHints(this.byClientPrefix, this.default_);
        }
    }
}
