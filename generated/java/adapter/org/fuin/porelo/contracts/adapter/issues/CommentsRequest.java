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
 * The request of Comments.
 *
 * @param access The instance and the token a call is made with, lent for that call alone; api is
 *     the instance's address.
 * @param board The member board.
 * @param issue The member issue.
 */
public record CommentsRequest(Access access, String board, String issue) implements WireRecord {

    /** How it is read. */
    public static final Shape<CommentsRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Access access = members_.required("access", Access.SHAPE);
                        final String board = members_.required("board", Shapes.TEXT);
                        final String issue = members_.required("issue", Shapes.TEXT);
                        if (!members_.sound() || access == null || board == null || issue == null) {
                            return null;
                        }
                        return new CommentsRequest(access, board, issue);
                    });

    /** Refuses a missing member and copies the lists. */
    public CommentsRequest {
        Objects.requireNonNull(access, "access");
        Objects.requireNonNull(board, "board");
        Objects.requireNonNull(issue, "issue");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<CommentsRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("access", this.access.toDocument());
        document.put("board", this.board);
        document.put("issue", this.issue);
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
        return new Builder().access(this.access).board(this.board).issue(this.issue);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "CommentsRequest[access, board, issue]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable Access access;
        private @Nullable String board;
        private @Nullable String issue;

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
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public CommentsRequest build() {
            return new CommentsRequest(
                    Objects.requireNonNull(this.access, "access"),
                    Objects.requireNonNull(this.board, "board"),
                    Objects.requireNonNull(this.issue, "issue"));
        }
    }
}
