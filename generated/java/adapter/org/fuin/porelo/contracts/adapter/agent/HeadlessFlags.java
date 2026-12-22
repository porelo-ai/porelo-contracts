package org.fuin.porelo.contracts.adapter.agent;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * How an agent's command line is assembled for a non-interactive run, each member the agent's own
 * spelling.
 *
 * @param promptFlag Flag introducing the prompt, for example "-p"; "" or absent when the agent
 *     takes the prompt positionally.
 * @param modelFlag Flag selecting a model.
 * @param maxTurnsFlag Flag limiting turns.
 * @param verboseFlag Flag enabling verbose output.
 * @param outputFormatFlags Flags selecting a machine-readable output format.
 */
public record HeadlessFlags(
        @Nullable String promptFlag,
        @Nullable String modelFlag,
        @Nullable String maxTurnsFlag,
        @Nullable String verboseFlag,
        @Nullable List<String> outputFormatFlags)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<HeadlessFlags> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String promptFlag = members_.optional("promptFlag", Shapes.TEXT);
                        final String modelFlag = members_.optional("modelFlag", Shapes.TEXT);
                        final String maxTurnsFlag = members_.optional("maxTurnsFlag", Shapes.TEXT);
                        final String verboseFlag = members_.optional("verboseFlag", Shapes.TEXT);
                        final List<String> outputFormatFlags =
                                members_.optional("outputFormatFlags", Shapes.list(Shapes.TEXT));
                        if (!members_.sound()) {
                            return null;
                        }
                        return new HeadlessFlags(
                                promptFlag,
                                modelFlag,
                                maxTurnsFlag,
                                verboseFlag,
                                outputFormatFlags);
                    });

    /** Refuses a missing member and copies the lists. */
    public HeadlessFlags {
        outputFormatFlags = outputFormatFlags == null ? null : List.copyOf(outputFormatFlags);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<HeadlessFlags> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        if (this.promptFlag != null) {
            document.put("promptFlag", this.promptFlag);
        }
        if (this.modelFlag != null) {
            document.put("modelFlag", this.modelFlag);
        }
        if (this.maxTurnsFlag != null) {
            document.put("maxTurnsFlag", this.maxTurnsFlag);
        }
        if (this.verboseFlag != null) {
            document.put("verboseFlag", this.verboseFlag);
        }
        if (this.outputFormatFlags != null) {
            document.put("outputFormatFlags", this.outputFormatFlags);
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
                .promptFlag(this.promptFlag)
                .modelFlag(this.modelFlag)
                .maxTurnsFlag(this.maxTurnsFlag)
                .verboseFlag(this.verboseFlag)
                .outputFormatFlags(this.outputFormatFlags);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "HeadlessFlags[promptFlag, modelFlag, maxTurnsFlag, verboseFlag, outputFormatFlags]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String promptFlag;
        private @Nullable String modelFlag;
        private @Nullable String maxTurnsFlag;
        private @Nullable String verboseFlag;
        private @Nullable List<String> outputFormatFlags;

        private Builder() {}

        /**
         * Sets promptFlag.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder promptFlag(final @Nullable String value) {
            this.promptFlag = value;
            return this;
        }

        /**
         * Sets modelFlag.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder modelFlag(final @Nullable String value) {
            this.modelFlag = value;
            return this;
        }

        /**
         * Sets maxTurnsFlag.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder maxTurnsFlag(final @Nullable String value) {
            this.maxTurnsFlag = value;
            return this;
        }

        /**
         * Sets verboseFlag.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder verboseFlag(final @Nullable String value) {
            this.verboseFlag = value;
            return this;
        }

        /**
         * Sets outputFormatFlags.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder outputFormatFlags(final @Nullable List<String> value) {
            this.outputFormatFlags = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public HeadlessFlags build() {
            return new HeadlessFlags(
                    this.promptFlag,
                    this.modelFlag,
                    this.maxTurnsFlag,
                    this.verboseFlag,
                    this.outputFormatFlags);
        }
    }
}
