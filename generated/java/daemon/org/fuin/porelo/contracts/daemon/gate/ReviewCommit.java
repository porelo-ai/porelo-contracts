package org.fuin.porelo.contracts.daemon.gate;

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
 * One commit of a pending push, with who made it.
 *
 * @param commit In full.
 * @param subject First line of the message.
 * @param author "name &lt;email&gt;", as git has them.
 * @param committer The member committer.
 * @param trailers The message's trailer lines, unfolded, as git reads them; empty when it has none.
 *     Subject, author, committer and each trailer are cut at 1000 code points, and at most 50
 *     trailers are given.
 * @param message The whole message, cut at 16384 code points; "" when git's answer could not be
 *     matched to each commit.
 */
public record ReviewCommit(
        String commit,
        String subject,
        String author,
        String committer,
        List<String> trailers,
        String message)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<ReviewCommit> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String commit = members_.required("commit", Shapes.TEXT);
                        final String subject = members_.required("subject", Shapes.TEXT);
                        final String author = members_.required("author", Shapes.TEXT);
                        final String committer = members_.required("committer", Shapes.TEXT);
                        final List<String> trailers =
                                members_.required("trailers", Shapes.list(Shapes.TEXT));
                        final String message = members_.required("message", Shapes.TEXT);
                        if (!members_.sound()
                                || commit == null
                                || subject == null
                                || author == null
                                || committer == null
                                || trailers == null
                                || message == null) {
                            return null;
                        }
                        return new ReviewCommit(
                                commit, subject, author, committer, trailers, message);
                    });

    /** Refuses a missing member and copies the lists. */
    public ReviewCommit {
        Objects.requireNonNull(commit, "commit");
        Objects.requireNonNull(subject, "subject");
        Objects.requireNonNull(author, "author");
        Objects.requireNonNull(committer, "committer");
        trailers = List.copyOf(trailers);
        Objects.requireNonNull(message, "message");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ReviewCommit> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("commit", this.commit);
        document.put("subject", this.subject);
        document.put("author", this.author);
        document.put("committer", this.committer);
        document.put("trailers", this.trailers);
        document.put("message", this.message);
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
                .commit(this.commit)
                .subject(this.subject)
                .author(this.author)
                .committer(this.committer)
                .trailers(this.trailers)
                .message(this.message);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ReviewCommit[commit, subject, author, committer, trailers, message]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String commit;
        private @Nullable String subject;
        private @Nullable String author;
        private @Nullable String committer;
        private @Nullable List<String> trailers;
        private @Nullable String message;

        private Builder() {}

        /**
         * Sets commit.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder commit(final String value) {
            this.commit = value;
            return this;
        }

        /**
         * Sets subject.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder subject(final String value) {
            this.subject = value;
            return this;
        }

        /**
         * Sets author.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder author(final String value) {
            this.author = value;
            return this;
        }

        /**
         * Sets committer.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder committer(final String value) {
            this.committer = value;
            return this;
        }

        /**
         * Sets trailers.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder trailers(final List<String> value) {
            this.trailers = value;
            return this;
        }

        /**
         * Sets message.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder message(final String value) {
            this.message = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ReviewCommit build() {
            return new ReviewCommit(
                    Objects.requireNonNull(this.commit, "commit"),
                    Objects.requireNonNull(this.subject, "subject"),
                    Objects.requireNonNull(this.author, "author"),
                    Objects.requireNonNull(this.committer, "committer"),
                    Objects.requireNonNull(this.trailers, "trailers"),
                    Objects.requireNonNull(this.message, "message"));
        }
    }
}
