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
 * The request of Labels.
 *
 * @param access The instance and the token a call is made with, lent for that call alone; api is
 *     the instance's address.
 * @param board The member board.
 * @param scope The member scope.
 */
public record LabelsRequest(Access access, String board, String scope) implements WireRecord {

    /** How it is read. */
    public static final Shape<LabelsRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Access access = members_.required("access", Access.SHAPE);
                        final String board = members_.required("board", Shapes.TEXT);
                        final String scope = members_.required("scope", Shapes.TEXT);
                        if (!members_.sound() || access == null || board == null || scope == null) {
                            return null;
                        }
                        return new LabelsRequest(access, board, scope);
                    });

    /** Refuses a missing member and copies the lists. */
    public LabelsRequest {
        Objects.requireNonNull(access, "access");
        Objects.requireNonNull(board, "board");
        Objects.requireNonNull(scope, "scope");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<LabelsRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("access", this.access.toDocument());
        document.put("board", this.board);
        document.put("scope", this.scope);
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
        return new Builder().access(this.access).board(this.board).scope(this.scope);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "LabelsRequest[access, board, scope]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable Access access;
        private @Nullable String board;
        private @Nullable String scope;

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
         * Sets scope.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder scope(final String value) {
            this.scope = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public LabelsRequest build() {
            return new LabelsRequest(
                    Objects.requireNonNull(this.access, "access"),
                    Objects.requireNonNull(this.board, "board"),
                    Objects.requireNonNull(this.scope, "scope"));
        }
    }
}
