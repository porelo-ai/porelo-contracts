package org.fuin.porelo.contracts.adapter.issues;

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
 * What became of one batch.
 *
 * @param batch The member batch.
 * @param kind What became of a batch. One of `written`, `conflict`, `notWritten`.
 * @param commands written
 * @param created written: local id -&gt; issue reference
 * @param comments written: command id -&gt; comment reference
 * @param issues written and conflict
 * @param changed conflict: issue reference -&gt; parts that changed
 * @param command notWritten
 * @param why notWritten
 */
public record BatchResult(
        String batch,
        BatchResultKind kind,
        @Nullable List<CommandResult> commands,
        @Nullable Map<String, String> created,
        @Nullable Map<String, String> comments,
        @Nullable List<Issue> issues,
        @Nullable Map<String, List<Part>> changed,
        @Nullable String command,
        @Nullable Failure why)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<BatchResult> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String batch = members_.required("batch", Shapes.TEXT);
                        final BatchResultKind kind =
                                members_.required("kind", Shapes.word(BatchResultKind::of));
                        final List<CommandResult> commands =
                                members_.optional("commands", Shapes.list(CommandResult.SHAPE));
                        final Map<String, String> created =
                                members_.optional("created", Shapes.map(Shapes.TEXT));
                        final Map<String, String> comments =
                                members_.optional("comments", Shapes.map(Shapes.TEXT));
                        final List<Issue> issues =
                                members_.optional("issues", Shapes.list(Issue.SHAPE));
                        final Map<String, List<Part>> changed =
                                members_.optional("changed", Shapes.map(Shapes.list(Part.SHAPE)));
                        final String command = members_.optional("command", Shapes.TEXT);
                        final Failure why = members_.optional("why", Failure.SHAPE);
                        if (!members_.sound() || batch == null || kind == null) {
                            return null;
                        }
                        return new BatchResult(
                                batch, kind, commands, created, comments, issues, changed, command,
                                why);
                    });

    /** Refuses a missing member and copies the lists. */
    public BatchResult {
        Objects.requireNonNull(batch, "batch");
        Objects.requireNonNull(kind, "kind");
        commands = commands == null ? null : List.copyOf(commands);
        created = created == null ? null : Shapes.copy(created);
        comments = comments == null ? null : Shapes.copy(comments);
        issues = issues == null ? null : List.copyOf(issues);
        changed = changed == null ? null : Shapes.copy(changed);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<BatchResult> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("batch", this.batch);
        document.put("kind", this.kind.text());
        if (this.commands != null) {
            document.put("commands", Shapes.each(this.commands, each1 -> each1.toDocument()));
        }
        if (this.created != null) {
            document.put("created", this.created);
        }
        if (this.comments != null) {
            document.put("comments", this.comments);
        }
        if (this.issues != null) {
            document.put("issues", Shapes.each(this.issues, each1 -> each1.toDocument()));
        }
        if (this.changed != null) {
            document.put(
                    "changed",
                    Shapes.eachValue(
                            this.changed,
                            each1 -> Shapes.each(each1, each2 -> each2.toDocument())));
        }
        if (this.command != null) {
            document.put("command", this.command);
        }
        if (this.why != null) {
            document.put("why", this.why.toDocument());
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
                .batch(this.batch)
                .kind(this.kind)
                .commands(this.commands)
                .created(this.created)
                .comments(this.comments)
                .issues(this.issues)
                .changed(this.changed)
                .command(this.command)
                .why(this.why);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "BatchResult[batch, kind, commands, created, comments, issues, changed, command,"
                   + " why]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String batch;
        private @Nullable BatchResultKind kind;
        private @Nullable List<CommandResult> commands;
        private @Nullable Map<String, String> created;
        private @Nullable Map<String, String> comments;
        private @Nullable List<Issue> issues;
        private @Nullable Map<String, List<Part>> changed;
        private @Nullable String command;
        private @Nullable Failure why;

        private Builder() {}

        /**
         * Sets batch.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder batch(final String value) {
            this.batch = value;
            return this;
        }

        /**
         * Sets kind.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder kind(final BatchResultKind value) {
            this.kind = value;
            return this;
        }

        /**
         * Sets commands.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder commands(final @Nullable List<CommandResult> value) {
            this.commands = value;
            return this;
        }

        /**
         * Sets created.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder created(final @Nullable Map<String, String> value) {
            this.created = value;
            return this;
        }

        /**
         * Sets comments.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder comments(final @Nullable Map<String, String> value) {
            this.comments = value;
            return this;
        }

        /**
         * Sets issues.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder issues(final @Nullable List<Issue> value) {
            this.issues = value;
            return this;
        }

        /**
         * Sets changed.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder changed(final @Nullable Map<String, List<Part>> value) {
            this.changed = value;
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
         * Sets why.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder why(final @Nullable Failure value) {
            this.why = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public BatchResult build() {
            return new BatchResult(
                    Objects.requireNonNull(this.batch, "batch"),
                    Objects.requireNonNull(this.kind, "kind"),
                    this.commands,
                    this.created,
                    this.comments,
                    this.issues,
                    this.changed,
                    this.command,
                    this.why);
        }
    }
}
