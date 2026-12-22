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
 * The answer of RecordCalls.
 *
 * @param toolCalls The member toolCalls.
 * @param next The member next.
 */
public record RecordCallsAnswer(List<ToolCall> toolCalls, @Nullable Long next)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<RecordCallsAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<ToolCall> toolCalls =
                                members_.required("toolCalls", Shapes.list(ToolCall.SHAPE));
                        final Long next = members_.optional("next", Shapes.WHOLE);
                        if (!members_.sound() || toolCalls == null) {
                            return null;
                        }
                        return new RecordCallsAnswer(toolCalls, next);
                    });

    /** Refuses a missing member and copies the lists. */
    public RecordCallsAnswer {
        toolCalls = List.copyOf(toolCalls);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<RecordCallsAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("toolCalls", Shapes.each(this.toolCalls, each1 -> each1.toDocument()));
        if (this.next != null) {
            document.put("next", this.next);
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
        return new Builder().toolCalls(this.toolCalls).next(this.next);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "RecordCallsAnswer[toolCalls, next]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<ToolCall> toolCalls;
        private @Nullable Long next;

        private Builder() {}

        /**
         * Sets toolCalls.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder toolCalls(final List<ToolCall> value) {
            this.toolCalls = value;
            return this;
        }

        /**
         * Sets next.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder next(final @Nullable Long value) {
            this.next = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public RecordCallsAnswer build() {
            return new RecordCallsAnswer(
                    Objects.requireNonNull(this.toolCalls, "toolCalls"), this.next);
        }
    }
}
