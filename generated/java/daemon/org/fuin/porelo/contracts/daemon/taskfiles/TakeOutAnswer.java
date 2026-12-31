package org.fuin.porelo.contracts.daemon.taskfiles;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The answer of TakeOut: one part, and what the whole file is.
 *
 * @param copy The copy every further part is read from, a name the daemon drew.
 * @param name The last segment of the path asked for. The agent chose it: it is a proposal to show
 *     as text, never a path to write to. The person chooses where the file goes; a client takes
 *     over no right to run it and never opens it by itself.
 * @param bytes The whole file's size.
 * @param sha256 The whole file's sha256, lower-case hex.
 * @param offset Where this part starts, as asked.
 * @param part The part, base64, at most 2 MiB (2 097 152 bytes) decoded; empty only where offset
 *     equals bytes.
 */
public record TakeOutAnswer(
        String copy, String name, long bytes, String sha256, long offset, String part)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<TakeOutAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String copy = members_.required("copy", Shapes.TEXT);
                        final String name = members_.required("name", Shapes.TEXT);
                        final Long bytes = members_.required("bytes", Shapes.WHOLE);
                        final String sha256 = members_.required("sha256", Shapes.TEXT);
                        final Long offset = members_.required("offset", Shapes.WHOLE);
                        final String part = members_.required("part", Shapes.TEXT);
                        if (!members_.sound()
                                || copy == null
                                || name == null
                                || bytes == null
                                || sha256 == null
                                || offset == null
                                || part == null) {
                            return null;
                        }
                        return new TakeOutAnswer(copy, name, bytes, sha256, offset, part);
                    });

    /** Refuses a missing member and copies the lists. */
    public TakeOutAnswer {
        Objects.requireNonNull(copy, "copy");
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(sha256, "sha256");
        Objects.requireNonNull(part, "part");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<TakeOutAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("copy", this.copy);
        document.put("name", this.name);
        document.put("bytes", this.bytes);
        document.put("sha256", this.sha256);
        document.put("offset", this.offset);
        document.put("part", this.part);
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
                .copy(this.copy)
                .name(this.name)
                .bytes(this.bytes)
                .sha256(this.sha256)
                .offset(this.offset)
                .part(this.part);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "TakeOutAnswer[copy, name, bytes, sha256, offset, part]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String copy;
        private @Nullable String name;
        private @Nullable Long bytes;
        private @Nullable String sha256;
        private @Nullable Long offset;
        private @Nullable String part;

        private Builder() {}

        /**
         * Sets copy.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder copy(final String value) {
            this.copy = value;
            return this;
        }

        /**
         * Sets name.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder name(final String value) {
            this.name = value;
            return this;
        }

        /**
         * Sets bytes.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder bytes(final long value) {
            this.bytes = value;
            return this;
        }

        /**
         * Sets sha256.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder sha256(final String value) {
            this.sha256 = value;
            return this;
        }

        /**
         * Sets offset.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder offset(final long value) {
            this.offset = value;
            return this;
        }

        /**
         * Sets part.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder part(final String value) {
            this.part = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public TakeOutAnswer build() {
            return new TakeOutAnswer(
                    Objects.requireNonNull(this.copy, "copy"),
                    Objects.requireNonNull(this.name, "name"),
                    Objects.requireNonNull(this.bytes, "bytes"),
                    Objects.requireNonNull(this.sha256, "sha256"),
                    Objects.requireNonNull(this.offset, "offset"),
                    Objects.requireNonNull(this.part, "part"));
        }
    }
}
