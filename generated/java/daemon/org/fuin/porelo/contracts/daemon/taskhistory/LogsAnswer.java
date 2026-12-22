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
 * The answer of Logs.
 *
 * @param logs The member logs.
 */
public record LogsAnswer(List<Log> logs) implements WireRecord {

    /** How it is read. */
    public static final Shape<LogsAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<Log> logs = members_.required("logs", Shapes.list(Log.SHAPE));
                        if (!members_.sound() || logs == null) {
                            return null;
                        }
                        return new LogsAnswer(logs);
                    });

    /** Refuses a missing member and copies the lists. */
    public LogsAnswer {
        logs = List.copyOf(logs);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<LogsAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("logs", Shapes.each(this.logs, each1 -> each1.toDocument()));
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
        return new Builder().logs(this.logs);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "LogsAnswer[logs]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<Log> logs;

        private Builder() {}

        /**
         * Sets logs.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder logs(final List<Log> value) {
            this.logs = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public LogsAnswer build() {
            return new LogsAnswer(Objects.requireNonNull(this.logs, "logs"));
        }
    }
}
