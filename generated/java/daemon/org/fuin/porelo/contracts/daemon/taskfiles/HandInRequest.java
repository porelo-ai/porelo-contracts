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
 * The request of HandIn.
 *
 * @param task The member task.
 * @param name A plain file name: not empty, at most 255 bytes, no '/', not starting with '.', no
 *     control characters.
 * @param bytes The whole file's size.
 * @param sha256 The whole file's sha256, lower-case hex.
 * @param offset Where this part starts.
 * @param part The part, base64.
 */
public record HandInRequest(
        String task, String name, long bytes, String sha256, long offset, String part)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<HandInRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String task = members_.required("task", Shapes.TEXT);
                        final String name = members_.required("name", Shapes.TEXT);
                        final Long bytes = members_.required("bytes", Shapes.WHOLE);
                        final String sha256 = members_.required("sha256", Shapes.TEXT);
                        final Long offset = members_.required("offset", Shapes.WHOLE);
                        final String part = members_.required("part", Shapes.TEXT);
                        if (!members_.sound()
                                || task == null
                                || name == null
                                || bytes == null
                                || sha256 == null
                                || offset == null
                                || part == null) {
                            return null;
                        }
                        return new HandInRequest(task, name, bytes, sha256, offset, part);
                    });

    /** Refuses a missing member and copies the lists. */
    public HandInRequest {
        Objects.requireNonNull(task, "task");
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
    public static Reading<HandInRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("task", this.task);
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
                .task(this.task)
                .name(this.name)
                .bytes(this.bytes)
                .sha256(this.sha256)
                .offset(this.offset)
                .part(this.part);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "HandInRequest[task, name, bytes, sha256, offset, part]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String task;
        private @Nullable String name;
        private @Nullable Long bytes;
        private @Nullable String sha256;
        private @Nullable Long offset;
        private @Nullable String part;

        private Builder() {}

        /**
         * Sets task.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder task(final String value) {
            this.task = value;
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
        public HandInRequest build() {
            return new HandInRequest(
                    Objects.requireNonNull(this.task, "task"),
                    Objects.requireNonNull(this.name, "name"),
                    Objects.requireNonNull(this.bytes, "bytes"),
                    Objects.requireNonNull(this.sha256, "sha256"),
                    Objects.requireNonNull(this.offset, "offset"),
                    Objects.requireNonNull(this.part, "part"));
        }
    }
}
