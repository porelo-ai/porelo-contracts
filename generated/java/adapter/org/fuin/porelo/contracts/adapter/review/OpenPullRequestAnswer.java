package org.fuin.porelo.contracts.adapter.review;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The answer of OpenPullRequest.
 *
 * @param url The member url.
 * @param opened The member opened.
 * @param number The pull request's number, opened now or found open; absent from an adapter that
 *     serves an older minor.
 */
public record OpenPullRequestAnswer(String url, boolean opened, @Nullable Long number)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<OpenPullRequestAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String url = members_.required("url", Shapes.TEXT);
                        final Boolean opened = members_.required("opened", Shapes.TRUTH);
                        final Long number = members_.optional("number", Shapes.WHOLE);
                        if (!members_.sound() || url == null || opened == null) {
                            return null;
                        }
                        return new OpenPullRequestAnswer(url, opened, number);
                    });

    /** Refuses a missing member and copies the lists. */
    public OpenPullRequestAnswer {
        Objects.requireNonNull(url, "url");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<OpenPullRequestAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("url", this.url);
        document.put("opened", this.opened);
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
        return new Builder().url(this.url).opened(this.opened).number(this.number);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "OpenPullRequestAnswer[url, opened, number]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String url;
        private @Nullable Boolean opened;
        private @Nullable Long number;

        private Builder() {}

        /**
         * Sets url.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder url(final String value) {
            this.url = value;
            return this;
        }

        /**
         * Sets opened.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder opened(final boolean value) {
            this.opened = value;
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
        public OpenPullRequestAnswer build() {
            return new OpenPullRequestAnswer(
                    Objects.requireNonNull(this.url, "url"),
                    Objects.requireNonNull(this.opened, "opened"),
                    this.number);
        }
    }
}
