package org.fuin.porelo.contracts.adapter.agent;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * How an agent's run ended, as the agent reads its own last event.
 *
 * @param finished Whether the prompt was answered to its end.
 * @param error Empty when finished; otherwise the text as the agent or its provider gave it. Absent
 *     means empty.
 * @param source Whose the error is: "provider" or "agent"; absent means "agent".
 * @param status The provider's HTTP status, when the provider refused.
 */
public record AgentEnd(
        boolean finished, @Nullable String error, @Nullable String source, @Nullable Long status)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<AgentEnd> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Boolean finished = members_.required("finished", Shapes.TRUTH);
                        final String error = members_.readable("error", Shapes.TEXT);
                        final String source = members_.readable("source", Shapes.TEXT);
                        final Long status = members_.optional("status", Shapes.WHOLE);
                        if (!members_.sound() || finished == null) {
                            return null;
                        }
                        return new AgentEnd(finished, error, source, status);
                    });

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<AgentEnd> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("finished", this.finished);
        if (this.error != null) {
            document.put("error", this.error);
        }
        if (this.source != null) {
            document.put("source", this.source);
        }
        if (this.status != null) {
            document.put("status", this.status);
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
        return new Builder()
                .finished(this.finished)
                .error(this.error)
                .source(this.source)
                .status(this.status);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "AgentEnd[finished, error, source, status]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable Boolean finished;
        private @Nullable String error;
        private @Nullable String source;
        private @Nullable Long status;

        private Builder() {}

        /**
         * Sets finished.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder finished(final boolean value) {
            this.finished = value;
            return this;
        }

        /**
         * Sets error.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder error(final @Nullable String value) {
            this.error = value;
            return this;
        }

        /**
         * Sets source.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder source(final @Nullable String value) {
            this.source = value;
            return this;
        }

        /**
         * Sets status.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder status(final @Nullable Long value) {
            this.status = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public AgentEnd build() {
            return new AgentEnd(
                    Objects.requireNonNull(this.finished, "finished"),
                    this.error,
                    this.source,
                    this.status);
        }
    }
}
