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
 * What became of one command.
 *
 * @param command The member command.
 * @param kind What became of a command. One of `done`, `unchanged`, `partly`, `failed`, `unknown`,
 *     `notSent`.
 * @param why partly, failed, unknown
 * @param lookedUp unknown: the tracker was asked to the end; never sent again then
 * @param matches unknown: the references found, when several match
 */
public record CommandResult(
        String command,
        CommandResultKind kind,
        @Nullable Failure why,
        @Nullable Boolean lookedUp,
        @Nullable List<String> matches)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<CommandResult> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String command = members_.required("command", Shapes.TEXT);
                        final CommandResultKind kind =
                                members_.required("kind", Shapes.word(CommandResultKind::of));
                        final Failure why = members_.optional("why", Failure.SHAPE);
                        final Boolean lookedUp = members_.optional("lookedUp", Shapes.TRUTH);
                        final List<String> matches =
                                members_.optional("matches", Shapes.list(Shapes.TEXT));
                        if (!members_.sound() || command == null || kind == null) {
                            return null;
                        }
                        return new CommandResult(command, kind, why, lookedUp, matches);
                    });

    /** Refuses a missing member and copies the lists. */
    public CommandResult {
        Objects.requireNonNull(command, "command");
        Objects.requireNonNull(kind, "kind");
        matches = matches == null ? null : List.copyOf(matches);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<CommandResult> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("command", this.command);
        document.put("kind", this.kind.text());
        if (this.why != null) {
            document.put("why", this.why.toDocument());
        }
        if (this.lookedUp != null) {
            document.put("lookedUp", this.lookedUp);
        }
        if (this.matches != null) {
            document.put("matches", this.matches);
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
                .command(this.command)
                .kind(this.kind)
                .why(this.why)
                .lookedUp(this.lookedUp)
                .matches(this.matches);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "CommandResult[command, kind, why, lookedUp, matches]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String command;
        private @Nullable CommandResultKind kind;
        private @Nullable Failure why;
        private @Nullable Boolean lookedUp;
        private @Nullable List<String> matches;

        private Builder() {}

        /**
         * Sets command.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder command(final String value) {
            this.command = value;
            return this;
        }

        /**
         * Sets kind.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder kind(final CommandResultKind value) {
            this.kind = value;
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
         * Sets lookedUp.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder lookedUp(final @Nullable Boolean value) {
            this.lookedUp = value;
            return this;
        }

        /**
         * Sets matches.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder matches(final @Nullable List<String> value) {
            this.matches = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public CommandResult build() {
            return new CommandResult(
                    Objects.requireNonNull(this.command, "command"),
                    Objects.requireNonNull(this.kind, "kind"),
                    this.why,
                    this.lookedUp,
                    this.matches);
        }
    }
}
