package org.fuin.porelo.contracts.daemon.egress;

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
 * The answer of Reach.
 *
 * @param rows The member rows.
 */
public record ReachAnswer(List<ReachRow> rows) implements WireRecord {

    /** How it is read. */
    public static final Shape<ReachAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<ReachRow> rows =
                                members_.required("rows", Shapes.list(ReachRow.SHAPE));
                        if (!members_.sound() || rows == null) {
                            return null;
                        }
                        return new ReachAnswer(rows);
                    });

    /** Refuses a missing member and copies the lists. */
    public ReachAnswer {
        rows = List.copyOf(rows);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ReachAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("rows", Shapes.each(this.rows, each1 -> each1.toDocument()));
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
        return new Builder().rows(this.rows);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ReachAnswer[rows]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<ReachRow> rows;

        private Builder() {}

        /**
         * Sets rows.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder rows(final List<ReachRow> value) {
            this.rows = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ReachAnswer build() {
            return new ReachAnswer(Objects.requireNonNull(this.rows, "rows"));
        }
    }
}
