package org.fuin.porelo.contracts.adapter.issues;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The request of Attach.
 *
 * @param access The instance and the token a call is made with, lent for that call alone; api is
 *     the instance's address.
 * @param board The member board.
 * @param issue The issue the file is for, in any of the board's scopes; the adapter writes nothing
 *     into it.
 * @param path The file to send: an absolute path without a "." or ".." part or "//", not under
 *     /proc, /sys or /dev, on which no link is followed, of a regular file. The adapter neither
 *     changes nor removes it.
 * @param name The file's name as the tracker is to show it: at most 255 bytes, no "/", no control
 *     character, not "." or "..", with an ending usual for its type, such as .jpg or .jpeg for
 *     image/jpeg, in upper or lower case.
 * @param contentType Its media type as type/subtype without parameters, one that
 *     limits.attachment.attach names.
 */
public record AttachRequest(
        Access access, String board, String issue, String path, String name, String contentType)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<AttachRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Access access = members_.required("access", Access.SHAPE);
                        final String board = members_.required("board", Shapes.TEXT);
                        final String issue = members_.required("issue", Shapes.TEXT);
                        final String path = members_.required("path", Shapes.TEXT);
                        final String name = members_.required("name", Shapes.TEXT);
                        final String contentType = members_.required("contentType", Shapes.TEXT);
                        if (!members_.sound()
                                || access == null
                                || board == null
                                || issue == null
                                || path == null
                                || name == null
                                || contentType == null) {
                            return null;
                        }
                        return new AttachRequest(access, board, issue, path, name, contentType);
                    });

    /** Refuses a missing member and copies the lists. */
    public AttachRequest {
        Objects.requireNonNull(access, "access");
        Objects.requireNonNull(board, "board");
        Objects.requireNonNull(issue, "issue");
        Objects.requireNonNull(path, "path");
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(contentType, "contentType");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<AttachRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("access", this.access.toDocument());
        document.put("board", this.board);
        document.put("issue", this.issue);
        document.put("path", this.path);
        document.put("name", this.name);
        document.put("contentType", this.contentType);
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
                .access(this.access)
                .board(this.board)
                .issue(this.issue)
                .path(this.path)
                .name(this.name)
                .contentType(this.contentType);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "AttachRequest[access, board, issue, path, name, contentType]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable Access access;
        private @Nullable String board;
        private @Nullable String issue;
        private @Nullable String path;
        private @Nullable String name;
        private @Nullable String contentType;

        private Builder() {}

        /**
         * Sets access.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder access(final Access value) {
            this.access = value;
            return this;
        }

        /**
         * Sets board.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder board(final String value) {
            this.board = value;
            return this;
        }

        /**
         * Sets issue.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder issue(final String value) {
            this.issue = value;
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
         * Sets contentType.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder contentType(final String value) {
            this.contentType = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public AttachRequest build() {
            return new AttachRequest(
                    Objects.requireNonNull(this.access, "access"),
                    Objects.requireNonNull(this.board, "board"),
                    Objects.requireNonNull(this.issue, "issue"),
                    Objects.requireNonNull(this.path, "path"),
                    Objects.requireNonNull(this.name, "name"),
                    Objects.requireNonNull(this.contentType, "contentType"));
        }
    }
}
