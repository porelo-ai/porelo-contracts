package org.fuin.porelo.contracts.daemon.taskhistory;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * output includes reasoning in every format; reasoning is the part of it a format names, and absent
 * for a format that names none. A total of tokens is input + cacheRead + cacheWrite + output, never
 * output plus reasoning.
 *
 * @param requests The member requests.
 * @param input Reported token totals. tokens is null only where no request of the set reported the
 *     kind; missing counts only the requests whose format reports the kind and whose reply left it
 *     out (a cut stream, a failed request), never one whose format does not report it. A line of a
 *     format Porelo does not know counts every kind it left out as missing.
 * @param cacheRead Reported token totals. tokens is null only where no request of the set reported
 *     the kind; missing counts only the requests whose format reports the kind and whose reply left
 *     it out (a cut stream, a failed request), never one whose format does not report it. A line of
 *     a format Porelo does not know counts every kind it left out as missing.
 * @param cacheWrite Reported token totals. tokens is null only where no request of the set reported
 *     the kind; missing counts only the requests whose format reports the kind and whose reply left
 *     it out (a cut stream, a failed request), never one whose format does not report it. A line of
 *     a format Porelo does not know counts every kind it left out as missing.
 * @param output Reported token totals. tokens is null only where no request of the set reported the
 *     kind; missing counts only the requests whose format reports the kind and whose reply left it
 *     out (a cut stream, a failed request), never one whose format does not report it. A line of a
 *     format Porelo does not know counts every kind it left out as missing.
 * @param reasoning Reported token totals. tokens is null only where no request of the set reported
 *     the kind; missing counts only the requests whose format reports the kind and whose reply left
 *     it out (a cut stream, a failed request), never one whose format does not report it. A line of
 *     a format Porelo does not know counts every kind it left out as missing.
 */
public record UsageTotals(
        long requests,
        UsageCount input,
        UsageCount cacheRead,
        UsageCount cacheWrite,
        UsageCount output,
        UsageCount reasoning)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<UsageTotals> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Long requests = members_.required("requests", Shapes.WHOLE);
                        final UsageCount input = members_.required("input", UsageCount.SHAPE);
                        final UsageCount cacheRead =
                                members_.required("cacheRead", UsageCount.SHAPE);
                        final UsageCount cacheWrite =
                                members_.required("cacheWrite", UsageCount.SHAPE);
                        final UsageCount output = members_.required("output", UsageCount.SHAPE);
                        final UsageCount reasoning =
                                members_.required("reasoning", UsageCount.SHAPE);
                        if (!members_.sound()
                                || requests == null
                                || input == null
                                || cacheRead == null
                                || cacheWrite == null
                                || output == null
                                || reasoning == null) {
                            return null;
                        }
                        return new UsageTotals(
                                requests, input, cacheRead, cacheWrite, output, reasoning);
                    });

    /** Refuses a missing member and copies the lists. */
    public UsageTotals {
        Objects.requireNonNull(input, "input");
        Objects.requireNonNull(cacheRead, "cacheRead");
        Objects.requireNonNull(cacheWrite, "cacheWrite");
        Objects.requireNonNull(output, "output");
        Objects.requireNonNull(reasoning, "reasoning");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<UsageTotals> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("requests", this.requests);
        document.put("input", this.input.toDocument());
        document.put("cacheRead", this.cacheRead.toDocument());
        document.put("cacheWrite", this.cacheWrite.toDocument());
        document.put("output", this.output.toDocument());
        document.put("reasoning", this.reasoning.toDocument());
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
                .requests(this.requests)
                .input(this.input)
                .cacheRead(this.cacheRead)
                .cacheWrite(this.cacheWrite)
                .output(this.output)
                .reasoning(this.reasoning);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "UsageTotals[requests, input, cacheRead, cacheWrite, output, reasoning]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable Long requests;
        private @Nullable UsageCount input;
        private @Nullable UsageCount cacheRead;
        private @Nullable UsageCount cacheWrite;
        private @Nullable UsageCount output;
        private @Nullable UsageCount reasoning;

        private Builder() {}

        /**
         * Sets requests.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder requests(final long value) {
            this.requests = value;
            return this;
        }

        /**
         * Sets input.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder input(final UsageCount value) {
            this.input = value;
            return this;
        }

        /**
         * Sets cacheRead.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder cacheRead(final UsageCount value) {
            this.cacheRead = value;
            return this;
        }

        /**
         * Sets cacheWrite.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder cacheWrite(final UsageCount value) {
            this.cacheWrite = value;
            return this;
        }

        /**
         * Sets output.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder output(final UsageCount value) {
            this.output = value;
            return this;
        }

        /**
         * Sets reasoning.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder reasoning(final UsageCount value) {
            this.reasoning = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public UsageTotals build() {
            return new UsageTotals(
                    Objects.requireNonNull(this.requests, "requests"),
                    Objects.requireNonNull(this.input, "input"),
                    Objects.requireNonNull(this.cacheRead, "cacheRead"),
                    Objects.requireNonNull(this.cacheWrite, "cacheWrite"),
                    Objects.requireNonNull(this.output, "output"),
                    Objects.requireNonNull(this.reasoning, "reasoning"));
        }
    }
}
