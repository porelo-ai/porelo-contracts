package org.fuin.porelo.contracts.daemon.gate;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.fuin.porelo.contracts.daemon.common.WorkTarget;
import org.jspecify.annotations.Nullable;

/**
 * A push waiting at the gate for a decision.
 *
 * @param name What Review, Approve and Reject take: the task's name for its own push,
 *     "&lt;task&gt;-rescued" for work rescued from it. The first lies in the mirror under
 *     refs/porelo/incoming/&lt;task&gt;, the second under refs/porelo/rescued/&lt;task&gt;. Take
 *     the ref from fetch, never put together from the name.
 * @param commit The member commit.
 * @param subject First line of the commit message.
 * @param waiting How long it has been waiting, as words: "4 minutes".
 * @param at When it arrived, ISO-8601.
 * @param fetch The `git fetch` that brings this push into a person's own clone of the repository,
 *     over their ssh, as "git fetch ssh://&lt;user&gt;&#64;&lt;host&gt;&lt;mirror&gt;
 *     refs/porelo/incoming/&lt;name&gt;:refs/remotes/porelo/&lt;name&gt;"; for rescued work,
 *     "&lt;task&gt;-rescued", from refs/porelo/rescued/&lt;task&gt;. The host is this machine's own
 *     name; a client that reached it by another may put that one in. Reading only: the work is the
 *     agent's and not reviewed - say to open it in the IDE's safe mode, and never to build or test
 *     it outside a container.
 * @param alreadyUpstream Whether the upstream already has this work: somebody pushed it there by
 *     hand, past the gate, as the last measurement of the upstream found. Reject refuses it without
 *     'force'. Absent from a daemon before this field.
 * @param author Who made the head commit, "name &lt;email&gt;" as git has them, and its message's
 *     trailer lines, unfolded, as git reads them ("Assisted-by: ..."). Shown as they come, never
 *     judged here. Absent from a daemon before these fields, for a ref that is not a commit, and
 *     when the ref has moved past `commit`. Each is cut at 1000 code points, and at most 50
 *     trailers are given.
 * @param committer The member committer.
 * @param trailers The member trailers.
 * @param message The head commit's whole message, cut at 16384 code points: a Co-Authored-By
 *     outside git's trailer block is in no trailer line, and is here. Absent where author is, and
 *     when git's answer could not be matched to the commit.
 * @param arrival What the gate decided when this commit arrived, as the account's event log records
 *     it: "accepted" when the task's certificate judged it, "accepted, unsigned" when the task has
 *     none and nothing could judge it. A checker's verdict, never the task's word. Absent when no
 *     arrival of this commit is recorded, and from a daemon before this field. Text for a person,
 *     shown and not parsed: today "accepted" or "accepted, unsigned", and an open set.
 * @param target Where Approve brings this work when its request names neither an upstream nor a
 *     branch: the target recorded at the task's start, or for work without a record the one its
 *     repository's entry gives. Absent in an offline project alone.
 * @param runtime As Task.runtime of TaskControl, as it stood when this push arrived. Absent, it is
 *     not known.
 * @param lacks As Task.lacks of TaskControl, as it stood when this push arrived. Empty, it lacked
 *     none; absent, nothing is known.
 * @param weaker As Task.weaker of TaskControl, as it stood when this push arrived. Absent, it reads
 *     as true.
 */
public record PendingPush(
        String name,
        String commit,
        String subject,
        String waiting,
        String at,
        String fetch,
        @Nullable Boolean alreadyUpstream,
        @Nullable String author,
        @Nullable String committer,
        @Nullable List<String> trailers,
        @Nullable String message,
        @Nullable String arrival,
        @Nullable WorkTarget target,
        @Nullable String runtime,
        @Nullable List<String> lacks,
        boolean weaker)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<PendingPush> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String name = members_.required("name", Shapes.TEXT);
                        final String commit = members_.required("commit", Shapes.TEXT);
                        final String subject = members_.required("subject", Shapes.TEXT);
                        final String waiting = members_.required("waiting", Shapes.TEXT);
                        final String at = members_.required("at", Shapes.TEXT);
                        final String fetch = members_.required("fetch", Shapes.TEXT);
                        final Boolean alreadyUpstream =
                                members_.optional("alreadyUpstream", Shapes.TRUTH);
                        final String author = members_.optional("author", Shapes.TEXT);
                        final String committer = members_.optional("committer", Shapes.TEXT);
                        final List<String> trailers =
                                members_.optional("trailers", Shapes.list(Shapes.TEXT));
                        final String message = members_.optional("message", Shapes.TEXT);
                        final String arrival = members_.optional("arrival", Shapes.TEXT);
                        final WorkTarget target = members_.optional("target", WorkTarget.SHAPE);
                        final String runtime = members_.optional("runtime", Shapes.TEXT);
                        final List<String> lacks =
                                members_.optional("lacks", Shapes.list(Shapes.TEXT));
                        final Boolean weaker =
                                Objects.requireNonNullElse(
                                        members_.optional("weaker", Shapes.TRUTH), true);
                        if (!members_.sound()
                                || name == null
                                || commit == null
                                || subject == null
                                || waiting == null
                                || at == null
                                || fetch == null) {
                            return null;
                        }
                        return new PendingPush(
                                name,
                                commit,
                                subject,
                                waiting,
                                at,
                                fetch,
                                alreadyUpstream,
                                author,
                                committer,
                                trailers,
                                message,
                                arrival,
                                target,
                                runtime,
                                lacks,
                                weaker);
                    });

    /** Refuses a missing member and copies the lists. */
    public PendingPush {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(commit, "commit");
        Objects.requireNonNull(subject, "subject");
        Objects.requireNonNull(waiting, "waiting");
        Objects.requireNonNull(at, "at");
        Objects.requireNonNull(fetch, "fetch");
        trailers = trailers == null ? null : List.copyOf(trailers);
        lacks = lacks == null ? null : List.copyOf(lacks);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PendingPush> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("name", this.name);
        document.put("commit", this.commit);
        document.put("subject", this.subject);
        document.put("waiting", this.waiting);
        document.put("at", this.at);
        document.put("fetch", this.fetch);
        if (this.alreadyUpstream != null) {
            document.put("alreadyUpstream", this.alreadyUpstream);
        }
        if (this.author != null) {
            document.put("author", this.author);
        }
        if (this.committer != null) {
            document.put("committer", this.committer);
        }
        if (this.trailers != null) {
            document.put("trailers", this.trailers);
        }
        if (this.message != null) {
            document.put("message", this.message);
        }
        if (this.arrival != null) {
            document.put("arrival", this.arrival);
        }
        if (this.target != null) {
            document.put("target", this.target.toDocument());
        }
        if (this.runtime != null) {
            document.put("runtime", this.runtime);
        }
        if (this.lacks != null) {
            document.put("lacks", this.lacks);
        }
        document.put("weaker", this.weaker);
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
                .name(this.name)
                .commit(this.commit)
                .subject(this.subject)
                .waiting(this.waiting)
                .at(this.at)
                .fetch(this.fetch)
                .alreadyUpstream(this.alreadyUpstream)
                .author(this.author)
                .committer(this.committer)
                .trailers(this.trailers)
                .message(this.message)
                .arrival(this.arrival)
                .target(this.target)
                .runtime(this.runtime)
                .lacks(this.lacks)
                .weaker(this.weaker);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PendingPush[name, commit, subject, waiting, at, fetch, alreadyUpstream, author,"
                   + " committer, trailers, message, arrival, target, runtime, lacks, weaker]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String name;
        private @Nullable String commit;
        private @Nullable String subject;
        private @Nullable String waiting;
        private @Nullable String at;
        private @Nullable String fetch;
        private @Nullable Boolean alreadyUpstream;
        private @Nullable String author;
        private @Nullable String committer;
        private @Nullable List<String> trailers;
        private @Nullable String message;
        private @Nullable String arrival;
        private @Nullable WorkTarget target;
        private @Nullable String runtime;
        private @Nullable List<String> lacks;
        private boolean weaker = true;

        private Builder() {}

        /**
         * Sets name.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder name(final String value) {
            this.name = value;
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
         * Sets subject.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder subject(final String value) {
            this.subject = value;
            return this;
        }

        /**
         * Sets waiting.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder waiting(final String value) {
            this.waiting = value;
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
         * Sets fetch.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder fetch(final String value) {
            this.fetch = value;
            return this;
        }

        /**
         * Sets alreadyUpstream.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder alreadyUpstream(final @Nullable Boolean value) {
            this.alreadyUpstream = value;
            return this;
        }

        /**
         * Sets author.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder author(final @Nullable String value) {
            this.author = value;
            return this;
        }

        /**
         * Sets committer.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder committer(final @Nullable String value) {
            this.committer = value;
            return this;
        }

        /**
         * Sets trailers.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder trailers(final @Nullable List<String> value) {
            this.trailers = value;
            return this;
        }

        /**
         * Sets message.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder message(final @Nullable String value) {
            this.message = value;
            return this;
        }

        /**
         * Sets arrival.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder arrival(final @Nullable String value) {
            this.arrival = value;
            return this;
        }

        /**
         * Sets target.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder target(final @Nullable WorkTarget value) {
            this.target = value;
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
         * @param value The value.
         * @return This builder.
         */
        public Builder weaker(final boolean value) {
            this.weaker = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PendingPush build() {
            return new PendingPush(
                    Objects.requireNonNull(this.name, "name"),
                    Objects.requireNonNull(this.commit, "commit"),
                    Objects.requireNonNull(this.subject, "subject"),
                    Objects.requireNonNull(this.waiting, "waiting"),
                    Objects.requireNonNull(this.at, "at"),
                    Objects.requireNonNull(this.fetch, "fetch"),
                    this.alreadyUpstream,
                    this.author,
                    this.committer,
                    this.trailers,
                    this.message,
                    this.arrival,
                    this.target,
                    this.runtime,
                    this.lacks,
                    this.weaker);
        }
    }
}
