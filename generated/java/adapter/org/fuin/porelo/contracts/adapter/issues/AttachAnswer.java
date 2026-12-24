package org.fuin.porelo.contracts.adapter.issues;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The answer of Attach.
 *
 * @param url The attachment's lasting address; absent while continues is true, always there once it
 *     is false.
 * @param continues The member continues.
 */
public record AttachAnswer(@Nullable String url, boolean continues) implements WireRecord {

    /** How it is read. */
    public static final Shape<AttachAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String url = members_.optional("url", Shapes.TEXT);
                        final Boolean continues = members_.required("continues", Shapes.TRUTH);
                        if (!members_.sound() || continues == null) {
                            return null;
                        }
                        return new AttachAnswer(url, continues);
                    });

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<AttachAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        if (this.url != null) {
            document.put("url", this.url);
        }
        document.put("continues", this.continues);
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
        return new Builder().url(this.url).continues(this.continues);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "AttachAnswer[url, continues]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String url;
        private @Nullable Boolean continues;

        private Builder() {}

        /**
         * Sets url.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder url(final @Nullable String value) {
            this.url = value;
            return this;
        }

        /**
         * Sets continues.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder continues(final boolean value) {
            this.continues = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public AttachAnswer build() {
            return new AttachAnswer(this.url, Objects.requireNonNull(this.continues, "continues"));
        }
    }
}
