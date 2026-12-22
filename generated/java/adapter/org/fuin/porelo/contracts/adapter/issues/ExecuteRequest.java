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
 * The request of Execute.
 *
 * @param access The instance and the token a call is made with, lent for that call alone; api is
 *     the instance's address.
 * @param board The member board.
 * @param batches The member batches.
 * @param withinMillis The member withinMillis.
 */
public record ExecuteRequest(Access access, String board, List<Batch> batches, long withinMillis)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<ExecuteRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Access access = members_.required("access", Access.SHAPE);
                        final String board = members_.required("board", Shapes.TEXT);
                        final List<Batch> batches =
                                members_.required("batches", Shapes.list(Batch.SHAPE));
                        final Long withinMillis = members_.required("withinMillis", Shapes.WHOLE);
                        if (!members_.sound()
                                || access == null
                                || board == null
                                || batches == null
                                || withinMillis == null) {
                            return null;
                        }
                        return new ExecuteRequest(access, board, batches, withinMillis);
                    });

    /** Refuses a missing member and copies the lists. */
    public ExecuteRequest {
        Objects.requireNonNull(access, "access");
        Objects.requireNonNull(board, "board");
        batches = List.copyOf(batches);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ExecuteRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("access", this.access.toDocument());
        document.put("board", this.board);
        document.put("batches", Shapes.each(this.batches, each1 -> each1.toDocument()));
        document.put("withinMillis", this.withinMillis);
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
                .batches(this.batches)
                .withinMillis(this.withinMillis);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ExecuteRequest[access, board, batches, withinMillis]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable Access access;
        private @Nullable String board;
        private @Nullable List<Batch> batches;
        private @Nullable Long withinMillis;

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
         * Sets batches.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder batches(final List<Batch> value) {
            this.batches = value;
            return this;
        }

        /**
         * Sets withinMillis.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder withinMillis(final long value) {
            this.withinMillis = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ExecuteRequest build() {
            return new ExecuteRequest(
                    Objects.requireNonNull(this.access, "access"),
                    Objects.requireNonNull(this.board, "board"),
                    Objects.requireNonNull(this.batches, "batches"),
                    Objects.requireNonNull(this.withinMillis, "withinMillis"));
        }
    }
}
