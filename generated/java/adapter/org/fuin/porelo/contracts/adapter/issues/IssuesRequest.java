package org.fuin.porelo.contracts.adapter.issues;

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
 * The request of Issues.
 *
 * @param access The instance and the token a call is made with, lent for that call alone; api is
 *     the instance's address.
 * @param board The member board.
 * @param refs The member refs.
 * @param related The member related.
 */
public record IssuesRequest(Access access, String board, List<String> refs, List<Related> related)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<IssuesRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Access access = members_.required("access", Access.SHAPE);
                        final String board = members_.required("board", Shapes.TEXT);
                        final List<String> refs =
                                members_.required("refs", Shapes.list(Shapes.TEXT));
                        final List<Related> related =
                                members_.required("related", Shapes.list(Shapes.word(Related::of)));
                        if (!members_.sound()
                                || access == null
                                || board == null
                                || refs == null
                                || related == null) {
                            return null;
                        }
                        return new IssuesRequest(access, board, refs, related);
                    });

    /** Refuses a missing member and copies the lists. */
    public IssuesRequest {
        Objects.requireNonNull(access, "access");
        Objects.requireNonNull(board, "board");
        refs = List.copyOf(refs);
        related = List.copyOf(related);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<IssuesRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("access", this.access.toDocument());
        document.put("board", this.board);
        document.put("refs", this.refs);
        document.put("related", Shapes.each(this.related, each1 -> each1.text()));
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
                .refs(this.refs)
                .related(this.related);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "IssuesRequest[access, board, refs, related]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable Access access;
        private @Nullable String board;
        private @Nullable List<String> refs;
        private @Nullable List<Related> related;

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
         * Sets refs.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder refs(final List<String> value) {
            this.refs = value;
            return this;
        }

        /**
         * Sets related.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder related(final List<Related> value) {
            this.related = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public IssuesRequest build() {
            return new IssuesRequest(
                    Objects.requireNonNull(this.access, "access"),
                    Objects.requireNonNull(this.board, "board"),
                    Objects.requireNonNull(this.refs, "refs"),
                    Objects.requireNonNull(this.related, "related"));
        }
    }
}
