package org.fuin.porelo.contracts.daemon.taskhistory;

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
 * The answer of Records.
 *
 * @param records The member records.
 * @param next Where the next page of Records starts: given by the daemon, passed back whole, never
 *     made by a client.
 */
public record RecordsAnswer(List<TaskRecord> records, @Nullable RecordsFrom next)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<RecordsAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<TaskRecord> records =
                                members_.required("records", Shapes.list(TaskRecord.SHAPE));
                        final RecordsFrom next = members_.optional("next", RecordsFrom.SHAPE);
                        if (!members_.sound() || records == null) {
                            return null;
                        }
                        return new RecordsAnswer(records, next);
                    });

    /** Refuses a missing member and copies the lists. */
    public RecordsAnswer {
        records = List.copyOf(records);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<RecordsAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("records", Shapes.each(this.records, each1 -> each1.toDocument()));
        if (this.next != null) {
            document.put("next", this.next.toDocument());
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
        return new Builder().records(this.records).next(this.next);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "RecordsAnswer[records, next]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<TaskRecord> records;
        private @Nullable RecordsFrom next;

        private Builder() {}

        /**
         * Sets records.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder records(final List<TaskRecord> value) {
            this.records = value;
            return this;
        }

        /**
         * Sets next.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder next(final @Nullable RecordsFrom value) {
            this.next = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public RecordsAnswer build() {
            return new RecordsAnswer(Objects.requireNonNull(this.records, "records"), this.next);
        }
    }
}
