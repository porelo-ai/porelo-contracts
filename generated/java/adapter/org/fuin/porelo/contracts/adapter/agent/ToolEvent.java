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
 * One moment of one tool call, as an agent reads it out of a line of its output. A start is joined
 * to its end by id, and a background job's start and end by jobId.
 *
 * @param line The index of the line it came from in the batch asked, from 0 up.
 * @param id The call's id, the same at its start and its end.
 * @param phase Whether the call starts or ends here.
 * @param tool The agent's own name for the tool; absent means "".
 * @param kind What kind of tool it is; absent or not readable means "other".
 * @param command A shell call's whole command line as the stream gives it, unmasked: Porelo masks
 *     it before anything is stored.
 * @param background Whether the call runs in the background, its end then the end of its job;
 *     absent means it does not.
 * @param jobId The background job's id, joining its start and its end.
 * @param at The stream's own time of this moment, ISO-8601; absent for Porelo to stamp the line's
 *     arrival.
 * @param name For a sub-agent's start, the name the sub-agent was given, such as the id of the
 *     issue it works on.
 * @param parent The id of the sub-agent call this call ran under; absent for one outside any
 *     sub-agent.
 * @param durationMs For an end, how long the call took in milliseconds as the stream says, from 0
 *     up.
 * @param usage For a sub-agent's end, the tokens the sub-agent spent as the stream says.
 */
public record ToolEvent(
        long line,
        String id,
        ToolPhase phase,
        @Nullable String tool,
        @Nullable ToolKind kind,
        @Nullable String command,
        @Nullable Boolean background,
        @Nullable String jobId,
        @Nullable String at,
        @Nullable String name,
        @Nullable String parent,
        @Nullable Long durationMs,
        @Nullable TokenCounts usage)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<ToolEvent> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Long line = members_.required("line", Shapes.WHOLE);
                        final String id = members_.required("id", Shapes.TEXT);
                        final ToolPhase phase =
                                members_.required("phase", Shapes.word(ToolPhase::of));
                        final String tool = members_.readable("tool", Shapes.TEXT);
                        final ToolKind kind = members_.readable("kind", Shapes.word(ToolKind::of));
                        final String command = members_.readable("command", Shapes.TEXT);
                        final Boolean background = members_.readable("background", Shapes.TRUTH);
                        final String jobId = members_.readable("jobId", Shapes.TEXT);
                        final String at = members_.readable("at", Shapes.TEXT);
                        final String name = members_.readable("name", Shapes.TEXT);
                        final String parent = members_.readable("parent", Shapes.TEXT);
                        final Long durationMs = members_.optional("durationMs", Shapes.WHOLE);
                        final TokenCounts usage = members_.optional("usage", TokenCounts.SHAPE);
                        if (!members_.sound() || line == null || id == null || phase == null) {
                            return null;
                        }
                        return new ToolEvent(
                                line,
                                id,
                                phase,
                                tool,
                                kind,
                                command,
                                background,
                                jobId,
                                at,
                                name,
                                parent,
                                durationMs,
                                usage);
                    });

    /** Refuses a missing member and copies the lists. */
    public ToolEvent {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(phase, "phase");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ToolEvent> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("line", this.line);
        document.put("id", this.id);
        document.put("phase", this.phase.text());
        if (this.tool != null) {
            document.put("tool", this.tool);
        }
        if (this.kind != null) {
            document.put("kind", this.kind.text());
        }
        if (this.command != null) {
            document.put("command", this.command);
        }
        if (this.background != null) {
            document.put("background", this.background);
        }
        if (this.jobId != null) {
            document.put("jobId", this.jobId);
        }
        if (this.at != null) {
            document.put("at", this.at);
        }
        if (this.name != null) {
            document.put("name", this.name);
        }
        if (this.parent != null) {
            document.put("parent", this.parent);
        }
        if (this.durationMs != null) {
            document.put("durationMs", this.durationMs);
        }
        if (this.usage != null) {
            document.put("usage", this.usage.toDocument());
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
                .line(this.line)
                .id(this.id)
                .phase(this.phase)
                .tool(this.tool)
                .kind(this.kind)
                .command(this.command)
                .background(this.background)
                .jobId(this.jobId)
                .at(this.at)
                .name(this.name)
                .parent(this.parent)
                .durationMs(this.durationMs)
                .usage(this.usage);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ToolEvent[line, id, phase, tool, kind, command, background, jobId, at, name,"
                   + " parent, durationMs, usage]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable Long line;
        private @Nullable String id;
        private @Nullable ToolPhase phase;
        private @Nullable String tool;
        private @Nullable ToolKind kind;
        private @Nullable String command;
        private @Nullable Boolean background;
        private @Nullable String jobId;
        private @Nullable String at;
        private @Nullable String name;
        private @Nullable String parent;
        private @Nullable Long durationMs;
        private @Nullable TokenCounts usage;

        private Builder() {}

        /**
         * Sets line.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder line(final long value) {
            this.line = value;
            return this;
        }

        /**
         * Sets id.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder id(final String value) {
            this.id = value;
            return this;
        }

        /**
         * Sets phase.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder phase(final ToolPhase value) {
            this.phase = value;
            return this;
        }

        /**
         * Sets tool.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder tool(final @Nullable String value) {
            this.tool = value;
            return this;
        }

        /**
         * Sets kind.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder kind(final @Nullable ToolKind value) {
            this.kind = value;
            return this;
        }

        /**
         * Sets command.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder command(final @Nullable String value) {
            this.command = value;
            return this;
        }

        /**
         * Sets background.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder background(final @Nullable Boolean value) {
            this.background = value;
            return this;
        }

        /**
         * Sets jobId.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder jobId(final @Nullable String value) {
            this.jobId = value;
            return this;
        }

        /**
         * Sets at.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder at(final @Nullable String value) {
            this.at = value;
            return this;
        }

        /**
         * Sets name.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder name(final @Nullable String value) {
            this.name = value;
            return this;
        }

        /**
         * Sets parent.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder parent(final @Nullable String value) {
            this.parent = value;
            return this;
        }

        /**
         * Sets durationMs.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder durationMs(final @Nullable Long value) {
            this.durationMs = value;
            return this;
        }

        /**
         * Sets usage.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder usage(final @Nullable TokenCounts value) {
            this.usage = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ToolEvent build() {
            return new ToolEvent(
                    Objects.requireNonNull(this.line, "line"),
                    Objects.requireNonNull(this.id, "id"),
                    Objects.requireNonNull(this.phase, "phase"),
                    this.tool,
                    this.kind,
                    this.command,
                    this.background,
                    this.jobId,
                    this.at,
                    this.name,
                    this.parent,
                    this.durationMs,
                    this.usage);
        }
    }
}
