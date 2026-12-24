package org.fuin.porelo.contracts.daemon.common;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * One file handed to a running task, as the record holds it.
 *
 * @param name As it appears in /porelo/files.
 * @param bytes The member bytes.
 * @param sha256 Of the content, lower-case hex.
 * @param at UTC, when it was complete in the task.
 * @param by Who handed it in: the account the call came from, or "porelo" for what Porelo hands in
 *     itself (a build's verdict and log). A client compares against "porelo", never guesses from
 *     the file's name.
 * @param run The task's run it went to: Task.run then.
 * @param from The https address a fetched file came from, as the task's porelo-mcp said it, never
 *     checked. Absent for a file a person or Porelo handed in, never empty.
 */
public record HandedFile(
        String name,
        long bytes,
        String sha256,
        String at,
        String by,
        String run,
        @Nullable String from)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<HandedFile> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String name = members_.required("name", Shapes.TEXT);
                        final Long bytes = members_.required("bytes", Shapes.WHOLE);
                        final String sha256 = members_.required("sha256", Shapes.TEXT);
                        final String at = members_.required("at", Shapes.TEXT);
                        final String by = members_.required("by", Shapes.TEXT);
                        final String run = members_.required("run", Shapes.TEXT);
                        final String from = members_.optional("from", Shapes.TEXT);
                        if (!members_.sound()
                                || name == null
                                || bytes == null
                                || sha256 == null
                                || at == null
                                || by == null
                                || run == null) {
                            return null;
                        }
                        return new HandedFile(name, bytes, sha256, at, by, run, from);
                    });

    /** Refuses a missing member and copies the lists. */
    public HandedFile {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(sha256, "sha256");
        Objects.requireNonNull(at, "at");
        Objects.requireNonNull(by, "by");
        Objects.requireNonNull(run, "run");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<HandedFile> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("name", this.name);
        document.put("bytes", this.bytes);
        document.put("sha256", this.sha256);
        document.put("at", this.at);
        document.put("by", this.by);
        document.put("run", this.run);
        if (this.from != null) {
            document.put("from", this.from);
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
                .name(this.name)
                .bytes(this.bytes)
                .sha256(this.sha256)
                .at(this.at)
                .by(this.by)
                .run(this.run)
                .from(this.from);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "HandedFile[name, bytes, sha256, at, by, run, from]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String name;
        private @Nullable Long bytes;
        private @Nullable String sha256;
        private @Nullable String at;
        private @Nullable String by;
        private @Nullable String run;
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
         * Sets at.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder at(final String value) {
            this.at = value;
            return this;
        }

        /**
         * Sets by.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder by(final String value) {
            this.by = value;
            return this;
        }

        /**
         * Sets run.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder run(final String value) {
            this.run = value;
            return this;
        }

        /**
         * Sets from.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder from(final @Nullable String value) {
            this.from = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public HandedFile build() {
            return new HandedFile(
                    Objects.requireNonNull(this.name, "name"),
                    Objects.requireNonNull(this.bytes, "bytes"),
                    Objects.requireNonNull(this.sha256, "sha256"),
                    Objects.requireNonNull(this.at, "at"),
                    Objects.requireNonNull(this.by, "by"),
                    Objects.requireNonNull(this.run, "run"),
                    this.from);
        }
    }
}
