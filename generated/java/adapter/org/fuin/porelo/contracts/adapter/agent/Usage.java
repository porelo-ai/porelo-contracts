package org.fuin.porelo.contracts.adapter.agent;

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
 * One answer's usage as the agent's provider reported it, read by the adapter from what porelo's
 * proxy saw. format: an opaque label of the answer's format, a name, which porelo writes as is.
 * modelAsked: the model the request named; modelAnswered: the one the answer named. The counts are
 * left out when the answer does not carry them or the reader cannot trust them. reported: the kinds
 * of count this answer's format carries, each one of "input", "cacheRead", "cacheWrite", "output",
 * "reasoning". tools: each tool name called, with its call count. reportedCost: a cost the answer
 * reports, by its name, as decimal text. finishReason: the answer's own. complete: the format's own
 * end mark was seen. error: the answer holds an error event or object. limitReached: true when the
 * answer says the agent's usage limit for this credential is reached, told by the answer's status,
 * its declared headers and its error object, never by generated text; absent when it says nothing
 * of a limit, never false (Porelo clears a limit on a positive answer). limitResets: when the limit
 * resets, ISO-8601 in UTC ending in Z, only with limitReached; absent when the provider names no
 * time, as for a spent paid balance.
 *
 * @param format The member format.
 * @param modelAsked The member modelAsked.
 * @param modelAnswered The member modelAnswered.
 * @param input The member input.
 * @param cacheRead The member cacheRead.
 * @param cacheWrite The member cacheWrite.
 * @param output The member output.
 * @param reasoning The member reasoning.
 * @param reported The member reported.
 * @param tools The member tools.
 * @param reportedCost The member reportedCost.
 * @param finishReason The member finishReason.
 * @param complete The member complete.
 * @param error The member error.
 * @param limitReached The member limitReached.
 * @param limitResets The member limitResets.
 */
public record Usage(
        String format,
        @Nullable String modelAsked,
        @Nullable String modelAnswered,
        @Nullable Long input,
        @Nullable Long cacheRead,
        @Nullable Long cacheWrite,
        @Nullable Long output,
        @Nullable Long reasoning,
        List<String> reported,
        Map<String, Long> tools,
        Map<String, String> reportedCost,
        @Nullable String finishReason,
        boolean complete,
        boolean error,
        @Nullable Boolean limitReached,
        @Nullable String limitResets)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<Usage> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String format = members_.required("format", Shapes.TEXT);
                        final String modelAsked = members_.optional("modelAsked", Shapes.TEXT);
                        final String modelAnswered =
                                members_.optional("modelAnswered", Shapes.TEXT);
                        final Long input = members_.optional("input", Shapes.WHOLE);
                        final Long cacheRead = members_.optional("cacheRead", Shapes.WHOLE);
                        final Long cacheWrite = members_.optional("cacheWrite", Shapes.WHOLE);
                        final Long output = members_.optional("output", Shapes.WHOLE);
                        final Long reasoning = members_.optional("reasoning", Shapes.WHOLE);
                        final List<String> reported =
                                members_.required("reported", Shapes.list(Shapes.TEXT));
                        final Map<String, Long> tools =
                                members_.required("tools", Shapes.map(Shapes.WHOLE));
                        final Map<String, String> reportedCost =
                                members_.required("reportedCost", Shapes.map(Shapes.TEXT));
                        final String finishReason = members_.optional("finishReason", Shapes.TEXT);
                        final Boolean complete = members_.required("complete", Shapes.TRUTH);
                        final Boolean error = members_.required("error", Shapes.TRUTH);
                        final Boolean limitReached =
                                members_.optional("limitReached", Shapes.TRUTH);
                        final String limitResets = members_.optional("limitResets", Shapes.TEXT);
                        if (!members_.sound()
                                || format == null
                                || reported == null
                                || tools == null
                                || reportedCost == null
                                || complete == null
                                || error == null) {
                            return null;
                        }
                        return new Usage(
                                format,
                                modelAsked,
                                modelAnswered,
                                input,
                                cacheRead,
                                cacheWrite,
                                output,
                                reasoning,
                                reported,
                                tools,
                                reportedCost,
                                finishReason,
                                complete,
                                error,
                                limitReached,
                                limitResets);
                    });

    /** Refuses a missing member and copies the lists. */
    public Usage {
        Objects.requireNonNull(format, "format");
        reported = List.copyOf(reported);
        tools = Shapes.copy(tools);
        reportedCost = Shapes.copy(reportedCost);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<Usage> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("format", this.format);
        if (this.modelAsked != null) {
            document.put("modelAsked", this.modelAsked);
        }
        if (this.modelAnswered != null) {
            document.put("modelAnswered", this.modelAnswered);
        }
        if (this.input != null) {
            document.put("input", this.input);
        }
        if (this.cacheRead != null) {
            document.put("cacheRead", this.cacheRead);
        }
        if (this.cacheWrite != null) {
            document.put("cacheWrite", this.cacheWrite);
        }
        if (this.output != null) {
            document.put("output", this.output);
        }
        if (this.reasoning != null) {
            document.put("reasoning", this.reasoning);
        }
        document.put("reported", this.reported);
        document.put("tools", this.tools);
        document.put("reportedCost", this.reportedCost);
        if (this.finishReason != null) {
            document.put("finishReason", this.finishReason);
        }
        document.put("complete", this.complete);
        document.put("error", this.error);
        if (this.limitReached != null) {
            document.put("limitReached", this.limitReached);
        }
        if (this.limitResets != null) {
            document.put("limitResets", this.limitResets);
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
                .format(this.format)
                .modelAsked(this.modelAsked)
                .modelAnswered(this.modelAnswered)
                .input(this.input)
                .cacheRead(this.cacheRead)
                .cacheWrite(this.cacheWrite)
                .output(this.output)
                .reasoning(this.reasoning)
                .reported(this.reported)
                .tools(this.tools)
                .reportedCost(this.reportedCost)
                .finishReason(this.finishReason)
                .complete(this.complete)
                .error(this.error)
                .limitReached(this.limitReached)
                .limitResets(this.limitResets);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "Usage[format, modelAsked, modelAnswered, input, cacheRead, cacheWrite, output,"
                   + " reasoning, reported, tools, reportedCost, finishReason, complete, error,"
                   + " limitReached, limitResets]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String format;
        private @Nullable String modelAsked;
        private @Nullable String modelAnswered;
        private @Nullable Long input;
        private @Nullable Long cacheRead;
        private @Nullable Long cacheWrite;
        private @Nullable Long output;
        private @Nullable Long reasoning;
        private @Nullable List<String> reported;
        private @Nullable Map<String, Long> tools;
        private @Nullable Map<String, String> reportedCost;
        private @Nullable String finishReason;
        private @Nullable Boolean complete;
        private @Nullable Boolean error;
        private @Nullable Boolean limitReached;
        private @Nullable String limitResets;

        private Builder() {}

        /**
         * Sets format.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder format(final String value) {
            this.format = value;
            return this;
        }

        /**
         * Sets modelAsked.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder modelAsked(final @Nullable String value) {
            this.modelAsked = value;
            return this;
        }

        /**
         * Sets modelAnswered.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder modelAnswered(final @Nullable String value) {
            this.modelAnswered = value;
            return this;
        }

        /**
         * Sets input.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder input(final @Nullable Long value) {
            this.input = value;
            return this;
        }

        /**
         * Sets cacheRead.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder cacheRead(final @Nullable Long value) {
            this.cacheRead = value;
            return this;
        }

        /**
         * Sets cacheWrite.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder cacheWrite(final @Nullable Long value) {
            this.cacheWrite = value;
            return this;
        }

        /**
         * Sets output.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder output(final @Nullable Long value) {
            this.output = value;
            return this;
        }

        /**
         * Sets reasoning.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder reasoning(final @Nullable Long value) {
            this.reasoning = value;
            return this;
        }

        /**
         * Sets reported.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder reported(final List<String> value) {
            this.reported = value;
            return this;
        }

        /**
         * Sets tools.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder tools(final Map<String, Long> value) {
            this.tools = value;
            return this;
        }

        /**
         * Sets reportedCost.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder reportedCost(final Map<String, String> value) {
            this.reportedCost = value;
            return this;
        }

        /**
         * Sets finishReason.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder finishReason(final @Nullable String value) {
            this.finishReason = value;
            return this;
        }

        /**
         * Sets complete.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder complete(final boolean value) {
            this.complete = value;
            return this;
        }

        /**
         * Sets error.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder error(final boolean value) {
            this.error = value;
            return this;
        }

        /**
         * Sets limitReached.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder limitReached(final @Nullable Boolean value) {
            this.limitReached = value;
            return this;
        }

        /**
         * Sets limitResets.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder limitResets(final @Nullable String value) {
            this.limitResets = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public Usage build() {
            return new Usage(
                    Objects.requireNonNull(this.format, "format"),
                    this.modelAsked,
                    this.modelAnswered,
                    this.input,
                    this.cacheRead,
                    this.cacheWrite,
                    this.output,
                    this.reasoning,
                    Objects.requireNonNull(this.reported, "reported"),
                    Objects.requireNonNull(this.tools, "tools"),
                    Objects.requireNonNull(this.reportedCost, "reportedCost"),
                    this.finishReason,
                    Objects.requireNonNull(this.complete, "complete"),
                    Objects.requireNonNull(this.error, "error"),
                    this.limitReached,
                    this.limitResets);
        }
    }
}
