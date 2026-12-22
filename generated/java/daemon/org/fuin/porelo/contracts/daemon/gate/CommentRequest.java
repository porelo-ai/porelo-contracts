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
 * The request of Comment.
 *
 * @param project The member project.
 * @param repository Which repository of the project.
 * @param name Ref name, from PendingPush.name.
 * @param commit The full commit the caller reviewed, from Review.commit; a push that moved past it
 *     is refused as MovedSinceReview, since the lines would point into another change.
 * @param path The file's path in the repository, as Review.files names it.
 * @param side old (the review's base) or new (the reviewed commit).
 * @param startLine The lines on that side, counted from 1, both ends included; endLine is never
 *     before startLine.
 * @param endLine The member endLine.
 * @param text What the comment says, as plain text.
 * @param replacement Lines proposed in place of startLine to endLine, on the new side only; ""
 *     proposes taking them out.
 * @param id A retry id: the same id with the same comment answers the comment kept first, never a
 *     second one.
 */
public record CommentRequest(
        String project,
        String repository,
        String name,
        String commit,
        String path,
        String side,
        long startLine,
        long endLine,
        String text,
        @Nullable String replacement,
        @Nullable String id)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<CommentRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String project = members_.required("project", Shapes.TEXT);
                        final String repository = members_.required("repository", Shapes.TEXT);
                        final String name = members_.required("name", Shapes.TEXT);
                        final String commit = members_.required("commit", Shapes.TEXT);
                        final String path = members_.required("path", Shapes.TEXT);
                        final String side = members_.required("side", Shapes.TEXT);
                        final Long startLine = members_.required("startLine", Shapes.WHOLE);
                        final Long endLine = members_.required("endLine", Shapes.WHOLE);
                        final String text = members_.required("text", Shapes.TEXT);
                        final String replacement = members_.optional("replacement", Shapes.TEXT);
                        final String id = members_.optional("id", Shapes.TEXT);
                        if (!members_.sound()
                                || project == null
                                || repository == null
                                || name == null
                                || commit == null
                                || path == null
                                || side == null
                                || startLine == null
                                || endLine == null
                                || text == null) {
                            return null;
                        }
                        return new CommentRequest(
                                project,
                                repository,
                                name,
                                commit,
                                path,
                                side,
                                startLine,
                                endLine,
                                text,
                                replacement,
                                id);
                    });

    /** Refuses a missing member and copies the lists. */
    public CommentRequest {
        Objects.requireNonNull(project, "project");
        Objects.requireNonNull(repository, "repository");
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(commit, "commit");
        Objects.requireNonNull(path, "path");
        Objects.requireNonNull(side, "side");
        Objects.requireNonNull(text, "text");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<CommentRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("project", this.project);
        document.put("repository", this.repository);
        document.put("name", this.name);
        document.put("commit", this.commit);
        document.put("path", this.path);
        document.put("side", this.side);
        document.put("startLine", this.startLine);
        document.put("endLine", this.endLine);
        document.put("text", this.text);
        if (this.replacement != null) {
            document.put("replacement", this.replacement);
        }
        if (this.id != null) {
            document.put("id", this.id);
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
                .project(this.project)
                .repository(this.repository)
                .name(this.name)
                .commit(this.commit)
                .path(this.path)
                .side(this.side)
                .startLine(this.startLine)
                .endLine(this.endLine)
                .text(this.text)
                .replacement(this.replacement)
                .id(this.id);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "CommentRequest[project, repository, name, commit, path, side, startLine, endLine,"
                   + " text, replacement, id]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String project;
        private @Nullable String repository;
        private @Nullable String name;
        private @Nullable String commit;
        private @Nullable String path;
        private @Nullable String side;
        private @Nullable Long startLine;
        private @Nullable Long endLine;
        private @Nullable String text;
        private @Nullable String replacement;
        private @Nullable String id;

        private Builder() {}

        /**
         * Sets project.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder project(final String value) {
            this.project = value;
            return this;
        }

        /**
         * Sets repository.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder repository(final String value) {
            this.repository = value;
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
         * Sets side.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder side(final String value) {
            this.side = value;
            return this;
        }

        /**
         * Sets startLine.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder startLine(final long value) {
            this.startLine = value;
            return this;
        }

        /**
         * Sets endLine.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder endLine(final long value) {
            this.endLine = value;
            return this;
        }

        /**
         * Sets text.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder text(final String value) {
            this.text = value;
            return this;
        }

        /**
         * Sets replacement.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder replacement(final @Nullable String value) {
            this.replacement = value;
            return this;
        }

        /**
         * Sets id.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder id(final @Nullable String value) {
            this.id = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public CommentRequest build() {
            return new CommentRequest(
                    Objects.requireNonNull(this.project, "project"),
                    Objects.requireNonNull(this.repository, "repository"),
                    Objects.requireNonNull(this.name, "name"),
                    Objects.requireNonNull(this.commit, "commit"),
                    Objects.requireNonNull(this.path, "path"),
                    Objects.requireNonNull(this.side, "side"),
                    Objects.requireNonNull(this.startLine, "startLine"),
                    Objects.requireNonNull(this.endLine, "endLine"),
                    Objects.requireNonNull(this.text, "text"),
                    this.replacement,
                    this.id);
        }
    }
}
