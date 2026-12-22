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
 * The request of BuildCommand.
 *
 * @param prompt The member prompt.
 * @param model The member model.
 * @param maxTurns The member maxTurns.
 * @param resumeSession The member resumeSession.
 * @param verbose The member verbose.
 * @param machineReadable The member machineReadable.
 * @param subagents The member subagents.
 */
public record BuildCommandRequest(
        String prompt,
        @Nullable String model,
        @Nullable Long maxTurns,
        @Nullable String resumeSession,
        @Nullable Boolean verbose,
        @Nullable Boolean machineReadable,
        @Nullable Long subagents)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<BuildCommandRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String prompt = members_.required("prompt", Shapes.TEXT);
                        final String model = members_.optional("model", Shapes.TEXT);
                        final Long maxTurns = members_.optional("maxTurns", Shapes.WHOLE);
                        final String resumeSession =
                                members_.optional("resumeSession", Shapes.TEXT);
                        final Boolean verbose = members_.optional("verbose", Shapes.TRUTH);
                        final Boolean machineReadable =
                                members_.optional("machineReadable", Shapes.TRUTH);
                        final Long subagents = members_.optional("subagents", Shapes.WHOLE);
                        if (!members_.sound() || prompt == null) {
                            return null;
                        }
                        return new BuildCommandRequest(
                                prompt,
                                model,
                                maxTurns,
                                resumeSession,
                                verbose,
                                machineReadable,
                                subagents);
                    });

    /** Refuses a missing member and copies the lists. */
    public BuildCommandRequest {
        Objects.requireNonNull(prompt, "prompt");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<BuildCommandRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("prompt", this.prompt);
        if (this.model != null) {
            document.put("model", this.model);
        }
        if (this.maxTurns != null) {
            document.put("maxTurns", this.maxTurns);
        }
        if (this.resumeSession != null) {
            document.put("resumeSession", this.resumeSession);
        }
        if (this.verbose != null) {
            document.put("verbose", this.verbose);
        }
        if (this.machineReadable != null) {
            document.put("machineReadable", this.machineReadable);
        }
        if (this.subagents != null) {
            document.put("subagents", this.subagents);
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
                .prompt(this.prompt)
                .model(this.model)
                .maxTurns(this.maxTurns)
                .resumeSession(this.resumeSession)
                .verbose(this.verbose)
                .machineReadable(this.machineReadable)
                .subagents(this.subagents);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "BuildCommandRequest[prompt, model, maxTurns, resumeSession, verbose,"
                   + " machineReadable, subagents]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String prompt;
        private @Nullable String model;
        private @Nullable Long maxTurns;
        private @Nullable String resumeSession;
        private @Nullable Boolean verbose;
        private @Nullable Boolean machineReadable;
        private @Nullable Long subagents;

        private Builder() {}

        /**
         * Sets prompt.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder prompt(final String value) {
            this.prompt = value;
            return this;
        }

        /**
         * Sets model.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder model(final @Nullable String value) {
            this.model = value;
            return this;
        }

        /**
         * Sets maxTurns.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder maxTurns(final @Nullable Long value) {
            this.maxTurns = value;
            return this;
        }

        /**
         * Sets resumeSession.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder resumeSession(final @Nullable String value) {
            this.resumeSession = value;
            return this;
        }

        /**
         * Sets verbose.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder verbose(final @Nullable Boolean value) {
            this.verbose = value;
            return this;
        }

        /**
         * Sets machineReadable.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder machineReadable(final @Nullable Boolean value) {
            this.machineReadable = value;
            return this;
        }

        /**
         * Sets subagents.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder subagents(final @Nullable Long value) {
            this.subagents = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public BuildCommandRequest build() {
            return new BuildCommandRequest(
                    Objects.requireNonNull(this.prompt, "prompt"),
                    this.model,
                    this.maxTurns,
                    this.resumeSession,
                    this.verbose,
                    this.machineReadable,
                    this.subagents);
        }
    }
}
