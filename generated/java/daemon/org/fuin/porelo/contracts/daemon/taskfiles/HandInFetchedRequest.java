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
 * The request of HandInFetched.
 *
 * @param name As HandIn takes it, and without a format character or a line or paragraph separator
 *     (Unicode Cf, Zl and Zp), which are InvalidParameter naming name.
 * @param bytes The whole file's size.
 * @param sha256 The whole file's sha256, lower-case hex.
 * @param offset Where this part starts.
 * @param part The part, base64.
 * @param from The address the file was fetched from: https, without a user, a query, a fragment or
 *     a control character, at most 2048 characters. Anything else, an empty one too, is
 *     InvalidParameter naming from.
 */
public record HandInFetchedRequest(
        String name, long bytes, String sha256, long offset, String part, String from)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<HandInFetchedRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String name = members_.required("name", Shapes.TEXT);
                        final Long bytes = members_.required("bytes", Shapes.WHOLE);
                        final String sha256 = members_.required("sha256", Shapes.TEXT);
                        final Long offset = members_.required("offset", Shapes.WHOLE);
                        final String part = members_.required("part", Shapes.TEXT);
                        final String from = members_.required("from", Shapes.TEXT);
                        if (!members_.sound()
                                || name == null
                                || bytes == null
                                || sha256 == null
                                || offset == null
                                || part == null
                                || from == null) {
                            return null;
                        }
                        return new HandInFetchedRequest(name, bytes, sha256, offset, part, from);
                    });

    /** Refuses a missing member and copies the lists. */
    public HandInFetchedRequest {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(sha256, "sha256");
        Objects.requireNonNull(part, "part");
        Objects.requireNonNull(from, "from");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<HandInFetchedRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("name", this.name);
        document.put("bytes", this.bytes);
        document.put("sha256", this.sha256);
        document.put("offset", this.offset);
        document.put("part", this.part);
        document.put("from", this.from);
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
                .name(this.name)
                .bytes(this.bytes)
                .sha256(this.sha256)
                .offset(this.offset)
                .part(this.part)
                .from(this.from);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "HandInFetchedRequest[name, bytes, sha256, offset, part, from]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String name;
        private @Nullable Long bytes;
        private @Nullable String sha256;
        private @Nullable Long offset;
        private @Nullable String part;
        private @Nullable String from;

        private Builder() {}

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
         * Sets from.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder from(final String value) {
            this.from = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public HandInFetchedRequest build() {
            return new HandInFetchedRequest(
                    Objects.requireNonNull(this.name, "name"),
                    Objects.requireNonNull(this.bytes, "bytes"),
                    Objects.requireNonNull(this.sha256, "sha256"),
                    Objects.requireNonNull(this.offset, "offset"),
                    Objects.requireNonNull(this.part, "part"),
                    Objects.requireNonNull(this.from, "from"));
        }
    }
}
