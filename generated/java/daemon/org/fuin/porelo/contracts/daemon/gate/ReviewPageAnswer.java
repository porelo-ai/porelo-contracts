package org.fuin.porelo.contracts.daemon.gate;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The answer of ReviewPage.
 *
 * @param files The one that matches part; the others absent.
 * @param commits The member commits.
 * @param text The member text.
 * @param next Where this part's next page starts; absent when this page ends it.
 */
public record ReviewPageAnswer(
        @Nullable List<ReviewFile> files,
        @Nullable List<ReviewCommit> commits,
        @Nullable String text,
        @Nullable Long next)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<ReviewPageAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<ReviewFile> files =
                                members_.optional("files", Shapes.list(ReviewFile.SHAPE));
                        final List<ReviewCommit> commits =
                                members_.optional("commits", Shapes.list(ReviewCommit.SHAPE));
                        final String text = members_.optional("text", Shapes.TEXT);
                        final Long next = members_.optional("next", Shapes.WHOLE);
                        if (!members_.sound()) {
                            return null;
                        }
                        return new ReviewPageAnswer(files, commits, text, next);
                    });

    /** Refuses a missing member and copies the lists. */
    public ReviewPageAnswer {
        files = files == null ? null : List.copyOf(files);
        commits = commits == null ? null : List.copyOf(commits);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ReviewPageAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        if (this.files != null) {
            document.put("files", Shapes.each(this.files, each1 -> each1.toDocument()));
        }
        if (this.commits != null) {
            document.put("commits", Shapes.each(this.commits, each1 -> each1.toDocument()));
        }
        if (this.text != null) {
            document.put("text", this.text);
        }
        if (this.next != null) {
            document.put("next", this.next);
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
                .files(this.files)
                .commits(this.commits)
                .text(this.text)
                .next(this.next);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ReviewPageAnswer[files, commits, text, next]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<ReviewFile> files;
        private @Nullable List<ReviewCommit> commits;
        private @Nullable String text;
        private @Nullable Long next;

        private Builder() {}

        /**
         * Sets files.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder files(final @Nullable List<ReviewFile> value) {
            this.files = value;
            return this;
        }

        /**
         * Sets commits.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder commits(final @Nullable List<ReviewCommit> value) {
            this.commits = value;
            return this;
        }

        /**
         * Sets text.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder text(final @Nullable String value) {
            this.text = value;
            return this;
        }

        /**
         * Sets next.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder next(final @Nullable Long value) {
            this.next = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ReviewPageAnswer build() {
            return new ReviewPageAnswer(this.files, this.commits, this.text, this.next);
        }
    }
}
