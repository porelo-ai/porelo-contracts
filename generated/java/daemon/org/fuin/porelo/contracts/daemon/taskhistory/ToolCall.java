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
 * One tool call of a task's unattended run, in Porelo's own format: each agent maps its stream into
 * it, and porelod keeps no provider's shape.
 *
 * @param task The task's container name.
 * @param id The agent's own id of the call, 1 to 128 characters of printable ASCII without a space;
 *     with run, it names one call of the record. Absent in older records.
 * @param parent The id of the sub-agent call of the same run it ran under, when that call started
 *     before it and had not ended; absent outside any sub-agent.
 * @param run The unattended run of the task it came from, counted from 1; absent in older records.
 * @param tool The agent's own name for the tool, 1 to 128 characters of printable ASCII, else "".
 * @param kind shell, edit, read, search, web, sub-agent, mcp or other; a kind the agent cannot tell
 *     is other. A later release may add one; show an unknown one by its text.
 * @param start ISO-8601, and where it came from: stream (the agent's own time), duration (the other
 *     end's time less or plus the duration the end gave) or arrival (when porelod read the line).
 * @param startFrom The member startFrom.
 * @param end Absent for a call the run never ended. A call in the background ends when its job
 *     ends, joined by the job's id.
 * @param endFrom The member endFrom.
 * @param command A shell call's whole command line, masked by porelod before it was stored: a
 *     token, password or key given as an option's value, an Authorization header's value, an
 *     environment value whose name ends in _TOKEN, _KEY, _SECRET or _PASSWORD, a URL's user
 *     information, a string shaped like a known credential (also inside a longer word) and every
 *     non-blank value of the vault read as ***, the rest of the line kept. Every command line is
 *     *** whole when the vault could not be read. Absent for any other kind.
 * @param background The member background.
 * @param subAgent The name a sub-agent was given by its agent: for a sub-agent call its own, else
 *     the sub-agent's it ran under, followed up through nested sub-agents. Absent outside any named
 *     sub-agent.
 * @param tokens For a sub-agent call, the tokens the sub-agent spent as its agent's stream gave
 *     them at its first end, each kind absent where it gave none; absent for every other call and
 *     where the stream gives none. The task's totals stay the usage record's.
 */
public record ToolCall(
        String task,
        @Nullable String id,
        @Nullable String parent,
        @Nullable Long run,
        String tool,
        String kind,
        String start,
        String startFrom,
        @Nullable String end,
        @Nullable String endFrom,
        @Nullable String command,
        boolean background,
        @Nullable String subAgent,
        @Nullable SubAgentTokens tokens)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<ToolCall> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String task = members_.required("task", Shapes.TEXT);
                        final String id = members_.optional("id", Shapes.TEXT);
                        final String parent = members_.optional("parent", Shapes.TEXT);
                        final Long run = members_.optional("run", Shapes.WHOLE);
                        final String tool = members_.required("tool", Shapes.TEXT);
                        final String kind = members_.required("kind", Shapes.TEXT);
                        final String start = members_.required("start", Shapes.TEXT);
                        final String startFrom = members_.required("startFrom", Shapes.TEXT);
                        final String end = members_.optional("end", Shapes.TEXT);
                        final String endFrom = members_.optional("endFrom", Shapes.TEXT);
                        final String command = members_.optional("command", Shapes.TEXT);
                        final Boolean background = members_.required("background", Shapes.TRUTH);
                        final String subAgent = members_.optional("subAgent", Shapes.TEXT);
                        final SubAgentTokens tokens =
                                members_.optional("tokens", SubAgentTokens.SHAPE);
                        if (!members_.sound()
                                || task == null
                                || tool == null
                                || kind == null
                                || start == null
                                || startFrom == null
                                || background == null) {
                            return null;
                        }
                        return new ToolCall(
                                task,
                                id,
                                parent,
                                run,
                                tool,
                                kind,
                                start,
                                startFrom,
                                end,
                                endFrom,
                                command,
                                background,
                                subAgent,
                                tokens);
                    });

    /** Refuses a missing member and copies the lists. */
    public ToolCall {
        Objects.requireNonNull(task, "task");
        Objects.requireNonNull(tool, "tool");
        Objects.requireNonNull(kind, "kind");
        Objects.requireNonNull(start, "start");
        Objects.requireNonNull(startFrom, "startFrom");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ToolCall> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("task", this.task);
        if (this.id != null) {
            document.put("id", this.id);
        }
        if (this.parent != null) {
            document.put("parent", this.parent);
        }
        if (this.run != null) {
            document.put("run", this.run);
        }
        document.put("tool", this.tool);
        document.put("kind", this.kind);
        document.put("start", this.start);
        document.put("startFrom", this.startFrom);
        if (this.end != null) {
            document.put("end", this.end);
        }
        if (this.endFrom != null) {
            document.put("endFrom", this.endFrom);
        }
        if (this.command != null) {
            document.put("command", this.command);
        }
        document.put("background", this.background);
        if (this.subAgent != null) {
            document.put("subAgent", this.subAgent);
        }
        if (this.tokens != null) {
            document.put("tokens", this.tokens.toDocument());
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
                .task(this.task)
                .id(this.id)
                .parent(this.parent)
                .run(this.run)
                .tool(this.tool)
                .kind(this.kind)
                .start(this.start)
                .startFrom(this.startFrom)
                .end(this.end)
                .endFrom(this.endFrom)
                .command(this.command)
                .background(this.background)
                .subAgent(this.subAgent)
                .tokens(this.tokens);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ToolCall[task, id, parent, run, tool, kind, start, startFrom, end, endFrom,"
                   + " command, background, subAgent, tokens]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String task;
        private @Nullable String id;
        private @Nullable String parent;
        private @Nullable Long run;
        private @Nullable String tool;
        private @Nullable String kind;
        private @Nullable String start;
        private @Nullable String startFrom;
        private @Nullable String end;
        private @Nullable String endFrom;
        private @Nullable String command;
        private @Nullable Boolean background;
        private @Nullable String subAgent;
        private @Nullable SubAgentTokens tokens;

        private Builder() {}

        /**
         * Sets task.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder task(final String value) {
            this.task = value;
            return this;
        }

        /**
         * Sets id.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder id(final @Nullable String value) {
            this.id = value;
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
         * Sets run.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder run(final @Nullable Long value) {
            this.run = value;
            return this;
        }

        /**
         * Sets tool.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder tool(final String value) {
            this.tool = value;
            return this;
        }

        /**
         * Sets kind.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder kind(final String value) {
            this.kind = value;
            return this;
        }

        /**
         * Sets start.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder start(final String value) {
            this.start = value;
            return this;
        }

        /**
         * Sets startFrom.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder startFrom(final String value) {
            this.startFrom = value;
            return this;
        }

        /**
         * Sets end.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder end(final @Nullable String value) {
            this.end = value;
            return this;
        }

        /**
         * Sets endFrom.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder endFrom(final @Nullable String value) {
            this.endFrom = value;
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
         * @param value The value.
         * @return This builder.
         */
        public Builder background(final boolean value) {
            this.background = value;
            return this;
        }

        /**
         * Sets subAgent.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder subAgent(final @Nullable String value) {
            this.subAgent = value;
            return this;
        }

        /**
         * Sets tokens.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder tokens(final @Nullable SubAgentTokens value) {
            this.tokens = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ToolCall build() {
            return new ToolCall(
                    Objects.requireNonNull(this.task, "task"),
                    this.id,
                    this.parent,
                    this.run,
                    Objects.requireNonNull(this.tool, "tool"),
                    Objects.requireNonNull(this.kind, "kind"),
                    Objects.requireNonNull(this.start, "start"),
                    Objects.requireNonNull(this.startFrom, "startFrom"),
                    this.end,
                    this.endFrom,
                    this.command,
                    Objects.requireNonNull(this.background, "background"),
                    this.subAgent,
                    this.tokens);
        }
    }
}
