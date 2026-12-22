package org.fuin.porelo.contracts.planner;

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
 * One save the outbox keeps for the person, a group of commands not written whole: refused by the
 * store before it wrote, or held after a command that may stand in part. Every group can be
 * dropped; one that is `resendable` can also be resent. Groups each of whose one command not yet
 * written makes exactly one change, to the same field of the same item and the same value, with the
 * same settledByMaker and earlier flags, repository and branch, fold into one line, told by its
 * newest group: its id, reason, changes, commands and flags, with the tries of every group folded.
 * A group with more than one command not yet written, or whose one command makes no change or more
 * than one, stays a line of its own.
 *
 * @param id A save's group of commands, drawn by the planner when the window's save is taken;
 *     opaque to the window, which compares it only for equality and sends it back to resend or drop
 *     the group.
 * @param saves Every group folded into the line, oldest first, its `id` last; the one group alone
 *     when nothing folds with it.
 * @param reason Why the save is held, in one plain sentence of the planner's fixed words for the
 *     reason of its first command refused or held, naming what the reason is about where there is
 *     something.
 * @param ending How the save stands: REFUSED when nothing of what is listed was written; UNKNOWN
 *     when it may have been written and the planner reads the board again by itself to tell, so a
 *     person need not decide yet; HELD when a person has to decide. Absent from a planner that does
 *     not tell it; `reason` says the same in words.
 * @param matches The items on the tracker that read like what the save makes, by their references,
 *     where the planner cannot tell whether one of them is the save's own; absent when it names
 *     none.
 * @param changes What the save would change, for every command of it not yet written, in their
 *     order: one line per field of an item. Empty when its commands change no field the board
 *     names, as a comment, a new item or a repository's labels do.
 * @param answer The forge's answer to the save's last try, as that try keeps it; absent when the
 *     last try kept none, as for a refusal the planner made itself, or when the save has no try.
 * @param tries The tries of the save that ended refused or held, oldest first, each kept with its
 *     time, how it ended, why and the forge's answer: at most the newest 100 of each command, at
 *     most the newest 1000 in all, the older left out. Empty for a save kept before its tries were.
 * @param settledByMaker Whether whoever made the group settles it, so that it is not sent again
 *     through this list; `resendable` is then false.
 * @param earlier Whether the group was kept from another repository or branch the project named
 *     before; it is never run against this one, so it can be dropped but not resent.
 * @param resendable Whether the group can be sent again by `resendSave`: false for one its maker
 *     settles, for one kept from another source, and for a text the store refused as not savable
 *     for its own words, which sent again could never pass. A window offers Resend only when true.
 * @param repository The clone URL of the repository the group was to be written to; present only
 *     when `earlier`.
 * @param branch The branch the group was to be written to; present only when `earlier` and that
 *     source named a branch.
 * @param commands Every command of the group in its order, those already written included, each
 *     with its own `state` and `ending`; what is still to be saved are those not DONE.
 */
public record HeldSave(
        String id,
        List<String> saves,
        String reason,
        @Nullable String ending,
        @Nullable List<String> matches,
        List<HeldChange> changes,
        @Nullable HeldAnswer answer,
        List<HeldTry> tries,
        boolean settledByMaker,
        boolean earlier,
        boolean resendable,
        @Nullable String repository,
        @Nullable String branch,
        List<HeldCommand> commands)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<HeldSave> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String id = members_.required("id", Shapes.TEXT);
                        final List<String> saves =
                                members_.required("saves", Shapes.list(Shapes.TEXT));
                        final String reason = members_.required("reason", Shapes.TEXT);
                        final String ending = members_.optional("ending", Shapes.TEXT);
                        final List<String> matches =
                                members_.optional("matches", Shapes.list(Shapes.TEXT));
                        final List<HeldChange> changes =
                                members_.required("changes", Shapes.list(HeldChange.SHAPE));
                        final HeldAnswer answer = members_.optional("answer", HeldAnswer.SHAPE);
                        final List<HeldTry> tries =
                                members_.required("tries", Shapes.list(HeldTry.SHAPE));
                        final Boolean settledByMaker =
                                members_.required("settledByMaker", Shapes.TRUTH);
                        final Boolean earlier = members_.required("earlier", Shapes.TRUTH);
                        final Boolean resendable = members_.required("resendable", Shapes.TRUTH);
                        final String repository = members_.optional("repository", Shapes.TEXT);
                        final String branch = members_.optional("branch", Shapes.TEXT);
                        final List<HeldCommand> commands =
                                members_.required("commands", Shapes.list(HeldCommand.SHAPE));
                        if (!members_.sound()
                                || id == null
                                || saves == null
                                || reason == null
                                || changes == null
                                || tries == null
                                || settledByMaker == null
                                || earlier == null
                                || resendable == null
                                || commands == null) {
                            return null;
                        }
                        return new HeldSave(
                                id,
                                saves,
                                reason,
                                ending,
                                matches,
                                changes,
                                answer,
                                tries,
                                settledByMaker,
                                earlier,
                                resendable,
                                repository,
                                branch,
                                commands);
                    });

    /** Refuses a missing member and copies the lists. */
    public HeldSave {
        Objects.requireNonNull(id, "id");
        saves = List.copyOf(saves);
        Objects.requireNonNull(reason, "reason");
        matches = matches == null ? null : List.copyOf(matches);
        changes = List.copyOf(changes);
        tries = List.copyOf(tries);
        commands = List.copyOf(commands);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<HeldSave> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("id", this.id);
        document.put("saves", this.saves);
        document.put("reason", this.reason);
        if (this.ending != null) {
            document.put("ending", this.ending);
        }
        if (this.matches != null) {
            document.put("matches", this.matches);
        }
        document.put("changes", Shapes.each(this.changes, each1 -> each1.toDocument()));
        if (this.answer != null) {
            document.put("answer", this.answer.toDocument());
        }
        document.put("tries", Shapes.each(this.tries, each1 -> each1.toDocument()));
        document.put("settledByMaker", this.settledByMaker);
        document.put("earlier", this.earlier);
        document.put("resendable", this.resendable);
        if (this.repository != null) {
            document.put("repository", this.repository);
        }
        if (this.branch != null) {
            document.put("branch", this.branch);
        }
        document.put("commands", Shapes.each(this.commands, each1 -> each1.toDocument()));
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
                .id(this.id)
                .saves(this.saves)
                .reason(this.reason)
                .ending(this.ending)
                .matches(this.matches)
                .changes(this.changes)
                .answer(this.answer)
                .tries(this.tries)
                .settledByMaker(this.settledByMaker)
                .earlier(this.earlier)
                .resendable(this.resendable)
                .repository(this.repository)
                .branch(this.branch)
                .commands(this.commands);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "HeldSave[id, saves, reason, ending, matches, changes, answer, tries,"
                   + " settledByMaker, earlier, resendable, repository, branch, commands]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String id;
        private @Nullable List<String> saves;
        private @Nullable String reason;
        private @Nullable String ending;
        private @Nullable List<String> matches;
        private @Nullable List<HeldChange> changes;
        private @Nullable HeldAnswer answer;
        private @Nullable List<HeldTry> tries;
        private @Nullable Boolean settledByMaker;
        private @Nullable Boolean earlier;
        private @Nullable Boolean resendable;
        private @Nullable String repository;
        private @Nullable String branch;
        private @Nullable List<HeldCommand> commands;

        private Builder() {}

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
         * Sets saves.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder saves(final List<String> value) {
            this.saves = value;
            return this;
        }

        /**
         * Sets reason.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder reason(final String value) {
            this.reason = value;
            return this;
        }

        /**
         * Sets ending.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder ending(final @Nullable String value) {
            this.ending = value;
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
         * Sets changes.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder changes(final List<HeldChange> value) {
            this.changes = value;
            return this;
        }

        /**
         * Sets answer.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder answer(final @Nullable HeldAnswer value) {
            this.answer = value;
            return this;
        }

        /**
         * Sets tries.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder tries(final List<HeldTry> value) {
            this.tries = value;
            return this;
        }

        /**
         * Sets settledByMaker.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder settledByMaker(final boolean value) {
            this.settledByMaker = value;
            return this;
        }

        /**
         * Sets earlier.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder earlier(final boolean value) {
            this.earlier = value;
            return this;
        }

        /**
         * Sets resendable.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder resendable(final boolean value) {
            this.resendable = value;
            return this;
        }

        /**
         * Sets repository.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder repository(final @Nullable String value) {
            this.repository = value;
            return this;
        }

        /**
         * Sets branch.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder branch(final @Nullable String value) {
            this.branch = value;
            return this;
        }

        /**
         * Sets commands.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder commands(final List<HeldCommand> value) {
            this.commands = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public HeldSave build() {
            return new HeldSave(
                    Objects.requireNonNull(this.id, "id"),
                    Objects.requireNonNull(this.saves, "saves"),
                    Objects.requireNonNull(this.reason, "reason"),
                    this.ending,
                    this.matches,
                    Objects.requireNonNull(this.changes, "changes"),
                    this.answer,
                    Objects.requireNonNull(this.tries, "tries"),
                    Objects.requireNonNull(this.settledByMaker, "settledByMaker"),
                    Objects.requireNonNull(this.earlier, "earlier"),
                    Objects.requireNonNull(this.resendable, "resendable"),
                    this.repository,
                    this.branch,
                    Objects.requireNonNull(this.commands, "commands"));
        }
    }
}
