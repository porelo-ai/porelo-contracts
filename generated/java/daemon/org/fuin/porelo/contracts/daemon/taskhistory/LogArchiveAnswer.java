package org.fuin.porelo.contracts.daemon.taskhistory;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The answer of LogArchive.
 *
 * @param path The member path.
 * @param files The member files.
 */
public record LogArchiveAnswer(String path, List<String> files) implements WireRecord {

    /** How it is read. */
    public static final Shape<LogArchiveAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String path = members_.required("path", Shapes.TEXT);
                        final List<String> files =
                                members_.required("files", Shapes.list(Shapes.TEXT));
                        if (!members_.sound() || path == null || files == null) {
                            return null;
                        }
                        return new LogArchiveAnswer(path, files);
                    });

    /** Refuses a missing member and copies the lists. */
    public LogArchiveAnswer {
        Objects.requireNonNull(path, "path");
        files = List.copyOf(files);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<LogArchiveAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("path", this.path);
        document.put("files", this.files);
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
        return new Builder().path(this.path).files(this.files);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "LogArchiveAnswer[path, files]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String path;
        private @Nullable List<String> files;

        private Builder() {}

        /**
         * Sets path.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder path(final String value) {
            this.path = value;
            return this;
        }

        /**
         * Sets files.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder files(final List<String> value) {
            this.files = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public LogArchiveAnswer build() {
            return new LogArchiveAnswer(
                    Objects.requireNonNull(this.path, "path"),
                    Objects.requireNonNull(this.files, "files"));
        }
    }
}
