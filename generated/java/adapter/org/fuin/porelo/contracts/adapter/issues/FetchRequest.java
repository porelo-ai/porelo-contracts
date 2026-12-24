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
 * The request of Fetch.
 *
 * @param access The instance and the token a call is made with, lent for that call alone; api is
 *     the instance's address.
 * @param board The member board.
 * @param issue The issue whose body links the attachment, in any of the board's scopes.
 * @param url The attachment's address, exactly as the issue's body has it.
 * @param into The file to write: an absolute path without a "." or ".." part or "//", not under
 *     /proc, /sys or /dev, on which no link is followed. Its folder is there and the file is not:
 *     the adapter makes it, with mode 0600.
 */
public record FetchRequest(Access access, String board, String issue, String url, String into)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<FetchRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Access access = members_.required("access", Access.SHAPE);
                        final String board = members_.required("board", Shapes.TEXT);
                        final String issue = members_.required("issue", Shapes.TEXT);
                        final String url = members_.required("url", Shapes.TEXT);
                        final String into = members_.required("into", Shapes.TEXT);
                        if (!members_.sound()
                                || access == null
                                || board == null
                                || issue == null
                                || url == null
                                || into == null) {
                            return null;
                        }
                        return new FetchRequest(access, board, issue, url, into);
                    });

    /** Refuses a missing member and copies the lists. */
    public FetchRequest {
        Objects.requireNonNull(access, "access");
        Objects.requireNonNull(board, "board");
        Objects.requireNonNull(issue, "issue");
        Objects.requireNonNull(url, "url");
        Objects.requireNonNull(into, "into");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<FetchRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("access", this.access.toDocument());
        document.put("board", this.board);
        document.put("issue", this.issue);
        document.put("url", this.url);
        document.put("into", this.into);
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
                .url(this.url)
                .into(this.into);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "FetchRequest[access, board, issue, url, into]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable Access access;
        private @Nullable String board;
        private @Nullable String issue;
        private @Nullable String url;
        private @Nullable String into;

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
         * Sets url.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder url(final String value) {
            this.url = value;
            return this;
        }

        /**
         * Sets into.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder into(final String value) {
            this.into = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public FetchRequest build() {
            return new FetchRequest(
                    Objects.requireNonNull(this.access, "access"),
                    Objects.requireNonNull(this.board, "board"),
                    Objects.requireNonNull(this.issue, "issue"),
                    Objects.requireNonNull(this.url, "url"),
                    Objects.requireNonNull(this.into, "into"));
        }
    }
}
