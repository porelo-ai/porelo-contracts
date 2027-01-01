package org.fuin.porelo.contracts.daemon.gate;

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
 * One review item held for the owner account's decision. Outgoing items come from a task's run and
 * go to its place once released; incoming items come from the place and reach the run once passed.
 * Only undecided items are listed, and released ones that did not arrive.
 *
 * @param id The hold's id, which DecideItem and EditItem name.
 * @param task The task whose run it belongs to.
 * @param place The place's name: a pull request's https address, or a gate push's
 *     "&lt;repository&gt;/&lt;name&gt;".
 * @param direction Which way a held item goes. One of `outgoing`, `incoming`.
 * @param destination Where it goes: for an outgoing item the place, for an incoming one the task's
 *     run.
 * @param operation What it does there: comment (opens a thread at a file's lines), reply (answers a
 *     thread) or resolve (marks a thread resolved; only a task's run sends one).
 * @param path A comment's file, repository-relative; absent for a reply.
 * @param side A comment's side: old (the base's file) or new (the reviewed commit's); absent for a
 *     reply.
 * @param startLine A comment's first and last line, inclusive, counted from 1; absent for a reply.
 * @param endLine The member endLine.
 * @param thread The thread a reply answers or a resolve marks, by its id at the place; absent for a
 *     comment.
 * @param suggestion A comment's proposed replacement of its lines, exact and unescaped; absent when
 *     it has none.
 * @param commit The commit the run pinned, in full; the item is written against it, but where
 *     originalCommit names another.
 * @param originalCommit The commit an incoming comment's path and lines are of, in full, when its
 *     thread is outdated: at commit, those lines may hold other code. Absent otherwise.
 *     HeldItemFile answers it as its commit.
 * @param text The item's exact text, unescaped: what is released is exactly this; absent for a
 *     resolve, which says nothing.
 * @param digest SHA-256 of the item's content (operation, path, side, lines, thread, text,
 *     suggestion; for a resolve the place, the pinned commit and the thread) in lowercase hex, as
 *     Porelo computes it; DecideItem and EditItem name the digest they were shown, and a client
 *     never computes it.
 * @param from The name of the forge account that wrote an incoming item, such as "octocat", which a
 *     client shows as "forge account octocat"; absent for an outgoing one.
 * @param mark Absent: the item came through a message its task signed with its certified key.
 *     unsigned: no certified key of the task signed it, as for a reviewer task off a host. Only an
 *     outgoing item carries it.
 * @param edited Present only as true: a person changed the text, so it is not the task's own
 *     wording. No part of the digest, as mark is not, and mark stays as it was.
 * @param at When it was held, UTC, RFC 3339, whole seconds.
 * @param run The run's number at its place for its task, from 1.
 * @param undelivered Absent: the item waits for its first decision. Otherwise it was released and
 *     did not arrive.
 * @param runtime As Task.runtime of TaskControl, as it stood when this item arrived. Absent on an
 *     incoming item; on an outgoing one, it is not known.
 * @param lacks As Task.lacks of TaskControl, as it stood when this item arrived. Empty, it lacked
 *     none. Absent on an incoming item; on an outgoing one, nothing is known.
 * @param weaker As Task.weaker of TaskControl, as it stood when this item arrived. Absent on an
 *     incoming item, where it says nothing; absent on an outgoing one, it reads as true.
 */
public record HeldItem(
        String id,
        String task,
        String place,
        String direction,
        String destination,
        String operation,
        @Nullable String path,
        @Nullable String side,
        @Nullable Long startLine,
        @Nullable Long endLine,
        @Nullable String thread,
        @Nullable String suggestion,
        String commit,
        @Nullable String originalCommit,
        @Nullable String text,
        String digest,
        @Nullable String from,
        @Nullable String mark,
        @Nullable Boolean edited,
        String at,
        long run,
        @Nullable HeldItemUndelivered undelivered,
        @Nullable String runtime,
        @Nullable List<String> lacks,
        @Nullable Boolean weaker)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<HeldItem> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String id = members_.required("id", Shapes.TEXT);
                        final String task = members_.required("task", Shapes.TEXT);
                        final String place = members_.required("place", Shapes.TEXT);
                        final String direction = members_.required("direction", Shapes.TEXT);
                        final String destination = members_.required("destination", Shapes.TEXT);
                        final String operation = members_.required("operation", Shapes.TEXT);
                        final String path = members_.optional("path", Shapes.TEXT);
                        final String side = members_.optional("side", Shapes.TEXT);
                        final Long startLine = members_.optional("startLine", Shapes.WHOLE);
                        final Long endLine = members_.optional("endLine", Shapes.WHOLE);
                        final String thread = members_.optional("thread", Shapes.TEXT);
                        final String suggestion = members_.optional("suggestion", Shapes.TEXT);
                        final String commit = members_.required("commit", Shapes.TEXT);
                        final String originalCommit =
                                members_.optional("originalCommit", Shapes.TEXT);
                        final String text = members_.optional("text", Shapes.TEXT);
                        final String digest = members_.required("digest", Shapes.TEXT);
                        final String from = members_.optional("from", Shapes.TEXT);
                        final String mark = members_.optional("mark", Shapes.TEXT);
                        final Boolean edited = members_.optional("edited", Shapes.TRUTH);
                        final String at = members_.required("at", Shapes.TEXT);
                        final Long run = members_.required("run", Shapes.WHOLE);
                        final HeldItemUndelivered undelivered =
                                members_.optional("undelivered", HeldItemUndelivered.SHAPE);
                        final String runtime = members_.optional("runtime", Shapes.TEXT);
                        final List<String> lacks =
                                members_.optional("lacks", Shapes.list(Shapes.TEXT));
                        final Boolean weaker = members_.optional("weaker", Shapes.TRUTH);
                        if (!members_.sound()
                                || id == null
                                || task == null
                                || place == null
                                || direction == null
                                || destination == null
                                || operation == null
                                || commit == null
                                || digest == null
                                || at == null
                                || run == null) {
                            return null;
                        }
                        return new HeldItem(
                                id,
                                task,
                                place,
                                direction,
                                destination,
                                operation,
                                path,
                                side,
                                startLine,
                                endLine,
                                thread,
                                suggestion,
                                commit,
                                originalCommit,
                                text,
                                digest,
                                from,
                                mark,
                                edited,
                                at,
                                run,
                                undelivered,
                                runtime,
                                lacks,
                                weaker);
                    });

    /** Refuses a missing member and copies the lists. */
    public HeldItem {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(task, "task");
        Objects.requireNonNull(place, "place");
        Objects.requireNonNull(direction, "direction");
        Objects.requireNonNull(destination, "destination");
        Objects.requireNonNull(operation, "operation");
        Objects.requireNonNull(commit, "commit");
        Objects.requireNonNull(digest, "digest");
        Objects.requireNonNull(at, "at");
        lacks = lacks == null ? null : List.copyOf(lacks);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<HeldItem> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("id", this.id);
        document.put("task", this.task);
        document.put("place", this.place);
        document.put("direction", this.direction);
        document.put("destination", this.destination);
        document.put("operation", this.operation);
        if (this.path != null) {
            document.put("path", this.path);
        }
        if (this.side != null) {
            document.put("side", this.side);
        }
        if (this.startLine != null) {
            document.put("startLine", this.startLine);
        }
        if (this.endLine != null) {
            document.put("endLine", this.endLine);
        }
        if (this.thread != null) {
            document.put("thread", this.thread);
        }
        if (this.suggestion != null) {
            document.put("suggestion", this.suggestion);
        }
        document.put("commit", this.commit);
        if (this.originalCommit != null) {
            document.put("originalCommit", this.originalCommit);
        }
        if (this.text != null) {
            document.put("text", this.text);
        }
        document.put("digest", this.digest);
        if (this.from != null) {
            document.put("from", this.from);
        }
        if (this.mark != null) {
            document.put("mark", this.mark);
        }
        if (this.edited != null) {
            document.put("edited", this.edited);
        }
        document.put("at", this.at);
        document.put("run", this.run);
        if (this.undelivered != null) {
            document.put("undelivered", this.undelivered.toDocument());
        }
        if (this.runtime != null) {
            document.put("runtime", this.runtime);
        }
        if (this.lacks != null) {
            document.put("lacks", this.lacks);
        }
        if (this.weaker != null) {
            document.put("weaker", this.weaker);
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
                .id(this.id)
                .task(this.task)
                .place(this.place)
                .direction(this.direction)
                .destination(this.destination)
                .operation(this.operation)
                .path(this.path)
                .side(this.side)
                .startLine(this.startLine)
                .endLine(this.endLine)
                .thread(this.thread)
                .suggestion(this.suggestion)
                .commit(this.commit)
                .originalCommit(this.originalCommit)
                .text(this.text)
                .digest(this.digest)
                .from(this.from)
                .mark(this.mark)
                .edited(this.edited)
                .at(this.at)
                .run(this.run)
                .undelivered(this.undelivered)
                .runtime(this.runtime)
                .lacks(this.lacks)
                .weaker(this.weaker);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "HeldItem[id, task, place, direction, destination, operation, path, side, startLine,"
                   + " endLine, thread, suggestion, commit, originalCommit, text, digest, from,"
                   + " mark, edited, at, run, undelivered, runtime, lacks, weaker]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String id;
        private @Nullable String task;
        private @Nullable String place;
        private @Nullable String direction;
        private @Nullable String destination;
        private @Nullable String operation;
        private @Nullable String path;
        private @Nullable String side;
        private @Nullable Long startLine;
        private @Nullable Long endLine;
        private @Nullable String thread;
        private @Nullable String suggestion;
        private @Nullable String commit;
        private @Nullable String originalCommit;
        private @Nullable String text;
        private @Nullable String digest;
        private @Nullable String from;
        private @Nullable String mark;
        private @Nullable Boolean edited;
        private @Nullable String at;
        private @Nullable Long run;
        private @Nullable HeldItemUndelivered undelivered;
        private @Nullable String runtime;
        private @Nullable List<String> lacks;
        private @Nullable Boolean weaker;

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
         * Sets place.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder place(final String value) {
            this.place = value;
            return this;
        }

        /**
         * Sets direction.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder direction(final String value) {
            this.direction = value;
            return this;
        }

        /**
         * Sets destination.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder destination(final String value) {
            this.destination = value;
            return this;
        }

        /**
         * Sets operation.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder operation(final String value) {
            this.operation = value;
            return this;
        }

        /**
         * Sets path.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder path(final @Nullable String value) {
            this.path = value;
            return this;
        }

        /**
         * Sets side.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder side(final @Nullable String value) {
            this.side = value;
            return this;
        }

        /**
         * Sets startLine.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder startLine(final @Nullable Long value) {
            this.startLine = value;
            return this;
        }

        /**
         * Sets endLine.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder endLine(final @Nullable Long value) {
            this.endLine = value;
            return this;
        }

        /**
         * Sets thread.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder thread(final @Nullable String value) {
            this.thread = value;
            return this;
        }

        /**
         * Sets suggestion.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder suggestion(final @Nullable String value) {
            this.suggestion = value;
            return this;
        }

        /**
         * Sets commit.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder commit(final String value) {
            this.commit = value;
            return this;
        }

        /**
         * Sets originalCommit.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder originalCommit(final @Nullable String value) {
            this.originalCommit = value;
            return this;
        }

        /**
         * Sets text.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder text(final @Nullable String value) {
            this.text = value;
            return this;
        }

        /**
         * Sets digest.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder digest(final String value) {
            this.digest = value;
            return this;
        }

        /**
         * Sets from.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder from(final @Nullable String value) {
            this.from = value;
            return this;
        }

        /**
         * Sets mark.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder mark(final @Nullable String value) {
            this.mark = value;
            return this;
        }

        /**
         * Sets edited.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder edited(final @Nullable Boolean value) {
            this.edited = value;
            return this;
        }

        /**
         * Sets at.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder at(final String value) {
            this.at = value;
            return this;
        }

        /**
         * Sets run.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder run(final long value) {
            this.run = value;
            return this;
        }

        /**
         * Sets undelivered.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder undelivered(final @Nullable HeldItemUndelivered value) {
            this.undelivered = value;
            return this;
        }

        /**
         * Sets runtime.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder runtime(final @Nullable String value) {
            this.runtime = value;
            return this;
        }

        /**
         * Sets lacks.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder lacks(final @Nullable List<String> value) {
            this.lacks = value;
            return this;
        }

        /**
         * Sets weaker.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder weaker(final @Nullable Boolean value) {
            this.weaker = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public HeldItem build() {
            return new HeldItem(
                    Objects.requireNonNull(this.id, "id"),
                    Objects.requireNonNull(this.task, "task"),
                    Objects.requireNonNull(this.place, "place"),
                    Objects.requireNonNull(this.direction, "direction"),
                    Objects.requireNonNull(this.destination, "destination"),
                    Objects.requireNonNull(this.operation, "operation"),
                    this.path,
                    this.side,
                    this.startLine,
                    this.endLine,
                    this.thread,
                    this.suggestion,
                    Objects.requireNonNull(this.commit, "commit"),
                    this.originalCommit,
                    this.text,
                    Objects.requireNonNull(this.digest, "digest"),
                    this.from,
                    this.mark,
                    this.edited,
                    Objects.requireNonNull(this.at, "at"),
                    Objects.requireNonNull(this.run, "run"),
                    this.undelivered,
                    this.runtime,
                    this.lacks,
                    this.weaker);
        }
    }
}
