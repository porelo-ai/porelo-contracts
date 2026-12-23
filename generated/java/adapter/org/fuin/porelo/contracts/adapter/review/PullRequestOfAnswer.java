package org.fuin.porelo.contracts.adapter.review;

import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The answer of PullRequestOf.
 *
 * @param url The member url.
 * @param number The pull request's number; absent where url is absent, and from an adapter that
 *     serves an older minor.
 */
public record PullRequestOfAnswer(@Nullable String url, @Nullable Long number)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<PullRequestOfAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String url = members_.optional("url", Shapes.TEXT);
                        final Long number = members_.optional("number", Shapes.WHOLE);
                        if (!members_.sound()) {
                            return null;
                        }
                        return new PullRequestOfAnswer(url, number);
                    });

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PullRequestOfAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        if (this.url != null) {
            document.put("url", this.url);
        }
        if (this.number != null) {
            document.put("number", this.number);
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
        return new Builder().url(this.url).number(this.number);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PullRequestOfAnswer[url, number]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String url;
        private @Nullable Long number;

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
         * Sets number.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder number(final @Nullable Long value) {
            this.number = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PullRequestOfAnswer build() {
            return new PullRequestOfAnswer(this.url, this.number);
        }
    }
}
