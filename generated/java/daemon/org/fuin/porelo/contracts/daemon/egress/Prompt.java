package org.fuin.porelo.contracts.daemon.egress;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * A connection a task tried to make and was stopped for.
 *
 * <p>This is the one event with a deadline. The task is blocked while it waits, and the watcher
 * gives up after its own timeout - so an interface that shows these must show them as they arrive,
 * which is why Prompts is a stream and not a poll.
 *
 * <p>The answer comes back on the same stream: the same destination again, with verdict set. An
 * interface should match it to the question by task and key rather than showing it twice.
 *
 * @param task Container name, for routing the answer back to the right task.
 * @param key Pass this to Decide unchanged. It is derived from the other fields, but the derivation
 *     is the daemon's and a client that rebuilt it would answer a prompt that does not exist.
 * @param destination Host or address the task asked for.
 * @param address The address the decision is about. Absent where the connection was reported
 *     without it.
 * @param protocol tcp or udp.
 * @param port The member port.
 * @param name On a question: the name the resolver answered the address for, "" when it answered
 *     none.
 * @param shown What to show a person: the name with the address, or the address, each with its
 *     port.
 * @param project The task's project.
 * @param source On an event carrying a verdict: where the decision came from, as Clearance names
 *     it.
 * @param at When it was blocked, ISO-8601 - and on an event carrying a verdict, when it was
 *     decided. "" on a question reported through Clearance, as 'prefix' and 'deadline' are. The two
 *     are the same field because they are the same event twice; keep the question's own value if
 *     you want the block time of an answered prompt.
 * @param prefix Where in the ruleset it was stopped, for an operator who needs to know which rule
 *     fired. Empty on an event carrying a verdict: nothing decided it a second time.
 * @param deadline When the watcher gives up, ISO-8601, on an open question. "" when it never will,
 *     and "" on an event carrying a verdict - nothing is waiting any more. A moment rather than a
 *     length, and computed where the timeout lives: an interface showing "three minutes left" would
 *     otherwise be doing arithmetic on a number nobody sent it. It is measured from when the
 *     question was asked rather than from "at", because "at" is when the connection was blocked and
 *     a reader that has fallen behind would publish a deadline already in the past. It belongs to
 *     the question, not to the packet. A dropped connection is retried, so the same destination
 *     arrives again while one question is open - "at" moves with each, the deadline does not.
 *     Recomputing it per event would hand a countdown a fresh minute every retry and it would never
 *     visibly run out.
 * @param verdict A destination is announced as open at most once. Its connection is retried and the
 *     watcher sees every retry, but a key it has already answered is not published again - so a
 *     client that took a settled question off screen never has it put back with buttons under it.
 *     Absent while the question is open. Once it is settled the same destination arrives again
 *     carrying "allow", "deny" or "timeout", and that is the only way an interface learns that a
 *     prompt ran out: nothing will ask about it again, so a question that simply stops arriving is
 *     indistinguishable from one still waiting for its operator. "withdrawn" ends a question
 *     without deciding it: a withdrawal of the destination's name came first, so an allow for it
 *     applied nothing. Its next retry is asked about again.
 * @param missed How many events were dropped since the previous one on this stream, because it was
 *     read more slowly than they arrived. Absent when none were. A dropped question is not asked
 *     again, so its task stays blocked until its deadline with nothing on screen. A client that
 *     sees this should tell its operator that questions may be waiting unseen, rather than go on as
 *     if it had seen everything.
 */
public record Prompt(
        String task,
        String key,
        String destination,
        @Nullable String address,
        String protocol,
        long port,
        @Nullable String name,
        @Nullable String shown,
        @Nullable String project,
        @Nullable String source,
        String at,
        String prefix,
        String deadline,
        @Nullable String verdict,
        @Nullable Long missed)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<Prompt> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String task = members_.required("task", Shapes.TEXT);
                        final String key = members_.required("key", Shapes.TEXT);
                        final String destination = members_.required("destination", Shapes.TEXT);
                        final String address = members_.optional("address", Shapes.TEXT);
                        final String protocol = members_.required("protocol", Shapes.TEXT);
                        final Long port = members_.required("port", Shapes.WHOLE);
                        final String name = members_.optional("name", Shapes.TEXT);
                        final String shown = members_.optional("shown", Shapes.TEXT);
                        final String project = members_.optional("project", Shapes.TEXT);
                        final String source = members_.optional("source", Shapes.TEXT);
                        final String at = members_.required("at", Shapes.TEXT);
                        final String prefix = members_.required("prefix", Shapes.TEXT);
                        final String deadline = members_.required("deadline", Shapes.TEXT);
                        final String verdict = members_.optional("verdict", Shapes.TEXT);
                        final Long missed = members_.optional("missed", Shapes.WHOLE);
                        if (!members_.sound()
                                || task == null
                                || key == null
                                || destination == null
                                || protocol == null
                                || port == null
                                || at == null
                                || prefix == null
                                || deadline == null) {
                            return null;
                        }
                        return new Prompt(
                                task,
                                key,
                                destination,
                                address,
                                protocol,
                                port,
                                name,
                                shown,
                                project,
                                source,
                                at,
                                prefix,
                                deadline,
                                verdict,
                                missed);
                    });

    /** Refuses a missing member and copies the lists. */
    public Prompt {
        Objects.requireNonNull(task, "task");
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(destination, "destination");
        Objects.requireNonNull(protocol, "protocol");
        Objects.requireNonNull(at, "at");
        Objects.requireNonNull(prefix, "prefix");
        Objects.requireNonNull(deadline, "deadline");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<Prompt> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("task", this.task);
        document.put("key", this.key);
        document.put("destination", this.destination);
        if (this.address != null) {
            document.put("address", this.address);
        }
        document.put("protocol", this.protocol);
        document.put("port", this.port);
        if (this.name != null) {
            document.put("name", this.name);
        }
        if (this.shown != null) {
            document.put("shown", this.shown);
        }
        if (this.project != null) {
            document.put("project", this.project);
        }
        if (this.source != null) {
            document.put("source", this.source);
        }
        document.put("at", this.at);
        document.put("prefix", this.prefix);
        document.put("deadline", this.deadline);
        if (this.verdict != null) {
            document.put("verdict", this.verdict);
        }
        if (this.missed != null) {
            document.put("missed", this.missed);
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
                .key(this.key)
                .destination(this.destination)
                .address(this.address)
                .protocol(this.protocol)
                .port(this.port)
                .name(this.name)
                .shown(this.shown)
                .project(this.project)
                .source(this.source)
                .at(this.at)
                .prefix(this.prefix)
                .deadline(this.deadline)
                .verdict(this.verdict)
                .missed(this.missed);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "Prompt[task, key, destination, address, protocol, port, name, shown, project,"
                   + " source, at, prefix, deadline, verdict, missed]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String task;
        private @Nullable String key;
        private @Nullable String destination;
        private @Nullable String address;
        private @Nullable String protocol;
        private @Nullable Long port;
        private @Nullable String name;
        private @Nullable String shown;
        private @Nullable String project;
        private @Nullable String source;
        private @Nullable String at;
        private @Nullable String prefix;
        private @Nullable String deadline;
        private @Nullable String verdict;
        private @Nullable Long missed;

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
         * Sets key.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder key(final String value) {
            this.key = value;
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
         * Sets address.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder address(final @Nullable String value) {
            this.address = value;
            return this;
        }

        /**
         * Sets protocol.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder protocol(final String value) {
            this.protocol = value;
            return this;
        }

        /**
         * Sets port.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder port(final long value) {
            this.port = value;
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
         * Sets shown.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder shown(final @Nullable String value) {
            this.shown = value;
            return this;
        }

        /**
         * Sets project.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder project(final @Nullable String value) {
            this.project = value;
            return this;
        }

        /**
         * Sets source.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder source(final @Nullable String value) {
            this.source = value;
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
         * Sets prefix.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder prefix(final String value) {
            this.prefix = value;
            return this;
        }

        /**
         * Sets deadline.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder deadline(final String value) {
            this.deadline = value;
            return this;
        }

        /**
         * Sets verdict.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder verdict(final @Nullable String value) {
            this.verdict = value;
            return this;
        }

        /**
         * Sets missed.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder missed(final @Nullable Long value) {
            this.missed = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public Prompt build() {
            return new Prompt(
                    Objects.requireNonNull(this.task, "task"),
                    Objects.requireNonNull(this.key, "key"),
                    Objects.requireNonNull(this.destination, "destination"),
                    this.address,
                    Objects.requireNonNull(this.protocol, "protocol"),
                    Objects.requireNonNull(this.port, "port"),
                    this.name,
                    this.shown,
                    this.project,
                    this.source,
                    Objects.requireNonNull(this.at, "at"),
                    Objects.requireNonNull(this.prefix, "prefix"),
                    Objects.requireNonNull(this.deadline, "deadline"),
                    this.verdict,
                    this.missed);
        }
    }
}
