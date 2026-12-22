package org.fuin.porelo.contracts.daemon.gate;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * How much of a Review there is when a part of it holds only its first page; ReviewPage gives the
 * rest.
 *
 * @param files Each part's whole size: entries for files and commits, UTF-8 bytes for log and diff.
 * @param commits The member commits.
 * @param logBytes The member logBytes.
 * @param diffBytes The member diffBytes.
 * @param filesNext Each part's next page, as ReviewPage.from; absent where Review already holds all
 *     of that part.
 * @param commitsNext The member commitsNext.
 * @param logNext The member logNext.
 * @param diffNext The member diffNext.
 * @param base The full base commit Review resolved and read against, "" for the whole history:
 *     ReviewPage.against.
 */
public record ReviewPaged(
        long files,
        long commits,
        long logBytes,
        long diffBytes,
        @Nullable Long filesNext,
        @Nullable Long commitsNext,
        @Nullable Long logNext,
        @Nullable Long diffNext,
        String base)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<ReviewPaged> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Long files = members_.required("files", Shapes.WHOLE);
                        final Long commits = members_.required("commits", Shapes.WHOLE);
                        final Long logBytes = members_.required("logBytes", Shapes.WHOLE);
                        final Long diffBytes = members_.required("diffBytes", Shapes.WHOLE);
                        final Long filesNext = members_.optional("filesNext", Shapes.WHOLE);
                        final Long commitsNext = members_.optional("commitsNext", Shapes.WHOLE);
                        final Long logNext = members_.optional("logNext", Shapes.WHOLE);
                        final Long diffNext = members_.optional("diffNext", Shapes.WHOLE);
                        final String base = members_.required("base", Shapes.TEXT);
                        if (!members_.sound()
                                || files == null
                                || commits == null
                                || logBytes == null
                                || diffBytes == null
                                || base == null) {
                            return null;
                        }
                        return new ReviewPaged(
                                files,
                                commits,
                                logBytes,
                                diffBytes,
                                filesNext,
                                commitsNext,
                                logNext,
                                diffNext,
                                base);
                    });

    /** Refuses a missing member and copies the lists. */
    public ReviewPaged {
        Objects.requireNonNull(base, "base");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ReviewPaged> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("files", this.files);
        document.put("commits", this.commits);
        document.put("logBytes", this.logBytes);
        document.put("diffBytes", this.diffBytes);
        if (this.filesNext != null) {
            document.put("filesNext", this.filesNext);
        }
        if (this.commitsNext != null) {
            document.put("commitsNext", this.commitsNext);
        }
        if (this.logNext != null) {
            document.put("logNext", this.logNext);
        }
        if (this.diffNext != null) {
            document.put("diffNext", this.diffNext);
        }
        document.put("base", this.base);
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
                .files(this.files)
                .commits(this.commits)
                .logBytes(this.logBytes)
                .diffBytes(this.diffBytes)
                .filesNext(this.filesNext)
                .commitsNext(this.commitsNext)
                .logNext(this.logNext)
                .diffNext(this.diffNext)
                .base(this.base);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ReviewPaged[files, commits, logBytes, diffBytes, filesNext, commitsNext, logNext,"
                   + " diffNext, base]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable Long files;
        private @Nullable Long commits;
        private @Nullable Long logBytes;
        private @Nullable Long diffBytes;
        private @Nullable Long filesNext;
        private @Nullable Long commitsNext;
        private @Nullable Long logNext;
        private @Nullable Long diffNext;
        private @Nullable String base;

        private Builder() {}

        /**
         * Sets files.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder files(final long value) {
            this.files = value;
            return this;
        }

        /**
         * Sets commits.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder commits(final long value) {
            this.commits = value;
            return this;
        }

        /**
         * Sets logBytes.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder logBytes(final long value) {
            this.logBytes = value;
            return this;
        }

        /**
         * Sets diffBytes.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder diffBytes(final long value) {
            this.diffBytes = value;
            return this;
        }

        /**
         * Sets filesNext.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder filesNext(final @Nullable Long value) {
            this.filesNext = value;
            return this;
        }

        /**
         * Sets commitsNext.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder commitsNext(final @Nullable Long value) {
            this.commitsNext = value;
            return this;
        }

        /**
         * Sets logNext.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder logNext(final @Nullable Long value) {
            this.logNext = value;
            return this;
        }

        /**
         * Sets diffNext.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder diffNext(final @Nullable Long value) {
            this.diffNext = value;
            return this;
        }

        /**
         * Sets base.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder base(final String value) {
            this.base = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ReviewPaged build() {
            return new ReviewPaged(
                    Objects.requireNonNull(this.files, "files"),
                    Objects.requireNonNull(this.commits, "commits"),
                    Objects.requireNonNull(this.logBytes, "logBytes"),
                    Objects.requireNonNull(this.diffBytes, "diffBytes"),
                    this.filesNext,
                    this.commitsNext,
                    this.logNext,
                    this.diffNext,
                    Objects.requireNonNull(this.base, "base"));
        }
    }
}
