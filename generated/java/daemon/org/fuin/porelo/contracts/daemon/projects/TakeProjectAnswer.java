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
 * The answer of TakeProject.
 *
 * @param file The member file.
 * @param reason The member reason.
 * @param words The member words.
 */
public record TakeProjectAnswer(String file, String reason, String words) implements WireRecord {

    /** How it is read. */
    public static final Shape<TakeProjectAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String file = members_.required("file", Shapes.TEXT);
                        final String reason = members_.required("reason", Shapes.TEXT);
                        final String words = members_.required("words", Shapes.TEXT);
                        if (!members_.sound() || file == null || reason == null || words == null) {
                            return null;
                        }
                        return new TakeProjectAnswer(file, reason, words);
                    });

    /** Refuses a missing member and copies the lists. */
    public TakeProjectAnswer {
        Objects.requireNonNull(file, "file");
        Objects.requireNonNull(reason, "reason");
        Objects.requireNonNull(words, "words");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<TakeProjectAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("file", this.file);
        document.put("reason", this.reason);
        document.put("words", this.words);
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
        return new Builder().file(this.file).reason(this.reason).words(this.words);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "TakeProjectAnswer[file, reason, words]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String file;
        private @Nullable String reason;
        private @Nullable String words;

        private Builder() {}

        /**
         * Sets file.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder file(final String value) {
            this.file = value;
            return this;
        }

        /**
         * Sets reason.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder reason(final String value) {
            this.reason = value;
            return this;
        }

        /**
         * Sets words.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder words(final String value) {
            this.words = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public TakeProjectAnswer build() {
            return new TakeProjectAnswer(
                    Objects.requireNonNull(this.file, "file"),
                    Objects.requireNonNull(this.reason, "reason"),
                    Objects.requireNonNull(this.words, "words"));
        }
    }
}
