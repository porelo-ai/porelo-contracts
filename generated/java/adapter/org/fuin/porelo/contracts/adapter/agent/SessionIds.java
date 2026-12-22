package org.fuin.porelo.contracts.adapter.agent;

import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * Where an agent names the session it is running. A record and its key are given together,
 * directory and suffix too, and at least one of the two pairs is.
 *
 * @param record The record an unattended run names its session in: fields, each a dotted path of at
 *     most four segments, and the values they must have. They describe a line of the agent's own
 *     log.
 * @param key The field of that record holding the id, a dotted path too.
 * @param directory Where an attached agent keeps its session files, absolute or relative to its
 *     home directory.
 * @param suffix What a session file's name ends in; the rest of the name is the id, and the newest
 *     such file names the session.
 * @param fileRecord The record a session file names its session in, when it differs from a run's;
 *     given only with directory.
 * @param fileKey The field of that record holding the id.
 */
public record SessionIds(
        @Nullable Map<String, @Nullable Object> record,
        @Nullable String key,
        @Nullable String directory,
        @Nullable String suffix,
        @Nullable Map<String, @Nullable Object> fileRecord,
        @Nullable String fileKey)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<SessionIds> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Map<String, @Nullable Object> record =
                                members_.optional("record", Shapes.freeObject());
                        final String key = members_.optional("key", Shapes.TEXT);
                        final String directory = members_.optional("directory", Shapes.TEXT);
                        final String suffix = members_.optional("suffix", Shapes.TEXT);
                        final Map<String, @Nullable Object> fileRecord =
                                members_.optional("fileRecord", Shapes.freeObject());
                        final String fileKey = members_.optional("fileKey", Shapes.TEXT);
                        if (!members_.sound()) {
                            return null;
                        }
                        return new SessionIds(record, key, directory, suffix, fileRecord, fileKey);
                    });

    /** Refuses a missing member and copies the lists. */
    public SessionIds {
        record = record == null ? null : Shapes.copy(record);
        fileRecord = fileRecord == null ? null : Shapes.copy(fileRecord);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<SessionIds> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        if (this.record != null) {
            document.put("record", this.record);
        }
        if (this.key != null) {
            document.put("key", this.key);
        }
        if (this.directory != null) {
            document.put("directory", this.directory);
        }
        if (this.suffix != null) {
            document.put("suffix", this.suffix);
        }
        if (this.fileRecord != null) {
            document.put("fileRecord", this.fileRecord);
        }
        if (this.fileKey != null) {
            document.put("fileKey", this.fileKey);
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
        return new Builder()
                .record(this.record)
                .key(this.key)
                .directory(this.directory)
                .suffix(this.suffix)
                .fileRecord(this.fileRecord)
                .fileKey(this.fileKey);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "SessionIds[record, key, directory, suffix, fileRecord, fileKey]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable Map<String, @Nullable Object> record;
        private @Nullable String key;
        private @Nullable String directory;
        private @Nullable String suffix;
        private @Nullable Map<String, @Nullable Object> fileRecord;
        private @Nullable String fileKey;

        private Builder() {}

        /**
         * Sets record.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder record(final @Nullable Map<String, @Nullable Object> value) {
            this.record = value;
            return this;
        }

        /**
         * Sets key.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder key(final @Nullable String value) {
            this.key = value;
            return this;
        }

        /**
         * Sets directory.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder directory(final @Nullable String value) {
            this.directory = value;
            return this;
        }

        /**
         * Sets suffix.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder suffix(final @Nullable String value) {
            this.suffix = value;
            return this;
        }

        /**
         * Sets fileRecord.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder fileRecord(final @Nullable Map<String, @Nullable Object> value) {
            this.fileRecord = value;
            return this;
        }

        /**
         * Sets fileKey.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder fileKey(final @Nullable String value) {
            this.fileKey = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public SessionIds build() {
            return new SessionIds(
                    this.record,
                    this.key,
                    this.directory,
                    this.suffix,
                    this.fileRecord,
                    this.fileKey);
        }
    }
}
