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
 * One comment on an issue.
 *
 * @param ref The member ref.
 * @param url The member url.
 * @param author Who wrote it.
 * @param written The member written.
 * @param text The member text.
 */
public record Comment(
        String ref, @Nullable String url, @Nullable Author author, String written, String text)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<Comment> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String ref = members_.required("ref", Shapes.TEXT);
                        final String url = members_.optional("url", Shapes.TEXT);
                        final Author author = members_.optional("author", Author.SHAPE);
                        final String written = members_.required("written", Shapes.TEXT);
                        final String text = members_.required("text", Shapes.TEXT);
                        if (!members_.sound() || ref == null || written == null || text == null) {
                            return null;
                        }
                        return new Comment(ref, url, author, written, text);
                    });

    /** Refuses a missing member and copies the lists. */
    public Comment {
        Objects.requireNonNull(ref, "ref");
        Objects.requireNonNull(written, "written");
        Objects.requireNonNull(text, "text");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<Comment> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("ref", this.ref);
        if (this.url != null) {
            document.put("url", this.url);
        }
        if (this.author != null) {
            document.put("author", this.author.toDocument());
        }
        document.put("written", this.written);
        document.put("text", this.text);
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
                .ref(this.ref)
                .url(this.url)
                .author(this.author)
                .written(this.written)
                .text(this.text);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "Comment[ref, url, author, written, text]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String ref;
        private @Nullable String url;
        private @Nullable Author author;
        private @Nullable String written;
        private @Nullable String text;

        private Builder() {}

        /**
         * Sets ref.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder ref(final String value) {
            this.ref = value;
            return this;
        }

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
         * Sets author.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder author(final @Nullable Author value) {
            this.author = value;
            return this;
        }

        /**
         * Sets written.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder written(final String value) {
            this.written = value;
            return this;
        }

        /**
         * Sets text.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder text(final String value) {
            this.text = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public Comment build() {
            return new Comment(
                    Objects.requireNonNull(this.ref, "ref"),
                    this.url,
                    this.author,
                    Objects.requireNonNull(this.written, "written"),
                    Objects.requireNonNull(this.text, "text"));
        }
    }
}
