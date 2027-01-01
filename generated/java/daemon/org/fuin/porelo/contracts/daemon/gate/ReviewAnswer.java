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
 * The answer of Review.
 *
 * @param commit The full commit whose evidence is returned, for Approve.commit. Absent from older
 *     daemons.
 * @param base The full commit the review was read against, "" for the whole history to commit: what
 *     ReviewPage.against takes. It is the commit that the request's against, or its default, stood
 *     for when the review was read, so it can lie outside commit's history. diff and files start
 *     where the two last met, or at base itself where they never met; log and commits hold what
 *     base lacks. A client that needs the files' old side fetches baseBranch from the mirror and
 *     looks for base in its history. It need not be there: the branch can have been rewritten
 *     since, and a start on landed work, on a pull request or on another task's branch has a base
 *     no branch need hold. For such a start alone the mirror has refs/porelo/base/&lt;task&gt;,
 *     &lt;task&gt; being name, or for rescued work the task it was rescued from. It stays while the
 *     push waits or its rescued work is kept, also after the task was removed; a new task of the
 *     same name takes it over once the earlier one's work landed. It holds the commit the task
 *     started on, which need not be base: compare the two, and where base is in neither place, say
 *     so rather than compare with another commit.
 * @param baseBranch The short name of the branch base was read from, "main" and not
 *     "refs/heads/main"; for a start on landed work, on a pull request or on another task's branch,
 *     the branch its start recorded. It never says that the task started there: a task without a
 *     recorded start is read against the branch the mirror's HEAD names. Absent where the request
 *     named against, where base is "", and for a task without a recorded start whose mirror's HEAD
 *     names no branch or a task's own. Given in every other case.
 * @param diff Unified diff, in the order of files: the dangerous first, reformatting and generated
 *     files last.
 * @param log Commit log over the same range: every commit it lists is in diff and files.
 * @param commits The same commits, newest first, each with who made it. Absent from a daemon before
 *     this field.
 * @param files What the push changes, ranked; the diff shows them in this order.
 * @param asked What the task that pushed this was asked, to show before the files - never compared
 *     with them. "" when it was started without an instruction; absent when the task is gone from
 *     this machine.
 * @param arrival What the gate decided when the waiting commit arrived, as PendingPush.arrival says
 *     it. Absent when no arrival of it is recorded, and from a daemon before this field. Text for a
 *     person, shown and not parsed: today "accepted" or "accepted, unsigned", and an open set.
 * @param cut Present when diff is not the whole patch: the reply would not fit one message. diff
 *     then ends at a file boundary and never holds part of a file. files, their ranks and log stay
 *     whole; the ranking was made from the whole change. Absent when diff is whole, and from a
 *     daemon before this field.
 * @param paged Present when files, commits, log or diff holds only its first page; ReviewPage gives
 *     the rest. Absent when all of it is here.
 * @param warnings Lines of text for a person, one for each: an installed forge adapter gave no
 *     usable describe, so what it declares (the CI files it names) did not take part in the
 *     ranking; or the task started on landed work nobody accepted, which diff and log leave out,
 *     naming its commit. Absent when there is none to say.
 * @param outsideSources In a checkout Porelo made, the changed files that lie in no source's
 *     directory, which no repository gets. Absent when there are none.
 * @param runtime As Task.runtime of TaskControl, as it stood when this push arrived. Absent, it is
 *     not known.
 * @param lacks As Task.lacks of TaskControl, as it stood when this push arrived. Empty, it lacked
 *     none; absent, nothing is known.
 * @param weaker As Task.weaker of TaskControl, as it stood when this push arrived. Absent, it reads
 *     as true.
 */
public record ReviewAnswer(
        @Nullable String commit,
        String base,
        @Nullable String baseBranch,
        String diff,
        String log,
        @Nullable List<ReviewCommit> commits,
        List<ReviewFile> files,
        @Nullable String asked,
        @Nullable String arrival,
        @Nullable ReviewCut cut,
        @Nullable ReviewPaged paged,
        @Nullable List<String> warnings,
        @Nullable List<String> outsideSources,
        @Nullable String runtime,
        @Nullable List<String> lacks,
        boolean weaker)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<ReviewAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String commit = members_.optional("commit", Shapes.TEXT);
                        final String base = members_.required("base", Shapes.TEXT);
                        final String baseBranch = members_.optional("baseBranch", Shapes.TEXT);
                        final String diff = members_.required("diff", Shapes.TEXT);
                        final String log = members_.required("log", Shapes.TEXT);
                        final List<ReviewCommit> commits =
                                members_.optional("commits", Shapes.list(ReviewCommit.SHAPE));
                        final List<ReviewFile> files =
                                members_.required("files", Shapes.list(ReviewFile.SHAPE));
                        final String asked = members_.optional("asked", Shapes.TEXT);
                        final String arrival = members_.optional("arrival", Shapes.TEXT);
                        final ReviewCut cut = members_.optional("cut", ReviewCut.SHAPE);
                        final ReviewPaged paged = members_.optional("paged", ReviewPaged.SHAPE);
                        final List<String> warnings =
                                members_.optional("warnings", Shapes.list(Shapes.TEXT));
                        final List<String> outsideSources =
                                members_.optional("outsideSources", Shapes.list(Shapes.TEXT));
                        final String runtime = members_.optional("runtime", Shapes.TEXT);
                        final List<String> lacks =
                                members_.optional("lacks", Shapes.list(Shapes.TEXT));
                        final Boolean weaker =
                                Objects.requireNonNullElse(
                                        members_.optional("weaker", Shapes.TRUTH), true);
                        if (!members_.sound()
                                || base == null
                                || diff == null
                                || log == null
                                || files == null) {
                            return null;
                        }
                        return new ReviewAnswer(
                                commit,
                                base,
                                baseBranch,
                                diff,
                                log,
                                commits,
                                files,
                                asked,
                                arrival,
                                cut,
                                paged,
                                warnings,
                                outsideSources,
                                runtime,
                                lacks,
                                weaker);
                    });

    /** Refuses a missing member and copies the lists. */
    public ReviewAnswer {
        Objects.requireNonNull(base, "base");
        Objects.requireNonNull(diff, "diff");
        Objects.requireNonNull(log, "log");
        commits = commits == null ? null : List.copyOf(commits);
        files = List.copyOf(files);
        warnings = warnings == null ? null : List.copyOf(warnings);
        outsideSources = outsideSources == null ? null : List.copyOf(outsideSources);
        lacks = lacks == null ? null : List.copyOf(lacks);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ReviewAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        if (this.commit != null) {
            document.put("commit", this.commit);
        }
        document.put("base", this.base);
        if (this.baseBranch != null) {
            document.put("baseBranch", this.baseBranch);
        }
        document.put("diff", this.diff);
        document.put("log", this.log);
        if (this.commits != null) {
            document.put("commits", Shapes.each(this.commits, each1 -> each1.toDocument()));
        }
        document.put("files", Shapes.each(this.files, each1 -> each1.toDocument()));
        if (this.asked != null) {
            document.put("asked", this.asked);
        }
        if (this.arrival != null) {
            document.put("arrival", this.arrival);
        }
        if (this.cut != null) {
            document.put("cut", this.cut.toDocument());
        }
        if (this.paged != null) {
            document.put("paged", this.paged.toDocument());
        }
        if (this.warnings != null) {
            document.put("warnings", this.warnings);
        }
        if (this.outsideSources != null) {
            document.put("outsideSources", this.outsideSources);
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
                .commit(this.commit)
                .base(this.base)
                .baseBranch(this.baseBranch)
                .diff(this.diff)
                .log(this.log)
                .commits(this.commits)
                .files(this.files)
                .asked(this.asked)
                .arrival(this.arrival)
                .cut(this.cut)
                .paged(this.paged)
                .warnings(this.warnings)
                .outsideSources(this.outsideSources)
                .runtime(this.runtime)
                .lacks(this.lacks)
                .weaker(this.weaker);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ReviewAnswer[commit, base, baseBranch, diff, log, commits, files, asked, arrival,"
                   + " cut, paged, warnings, outsideSources, runtime, lacks, weaker]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String commit;
        private @Nullable String base;
        private @Nullable String baseBranch;
        private @Nullable String diff;
        private @Nullable String log;
        private @Nullable List<ReviewCommit> commits;
        private @Nullable List<ReviewFile> files;
        private @Nullable String asked;
        private @Nullable String arrival;
        private @Nullable ReviewCut cut;
        private @Nullable ReviewPaged paged;
        private @Nullable List<String> warnings;
        private @Nullable List<String> outsideSources;
        private @Nullable String runtime;
        private @Nullable List<String> lacks;
        private boolean weaker = true;

        private Builder() {}

        /**
         * Sets commit.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder commit(final @Nullable String value) {
            this.commit = value;
            return this;
        }

        /**
         * Sets base.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder base(final String value) {
            this.base = value;
            return this;
        }

        /**
         * Sets baseBranch.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder baseBranch(final @Nullable String value) {
            this.baseBranch = value;
            return this;
        }

        /**
         * Sets diff.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder diff(final String value) {
            this.diff = value;
            return this;
        }

        /**
         * Sets log.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder log(final String value) {
            this.log = value;
            return this;
        }

        /**
         * Sets commits.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder commits(final @Nullable List<ReviewCommit> value) {
            this.commits = value;
            return this;
        }

        /**
         * Sets files.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder files(final List<ReviewFile> value) {
            this.files = value;
            return this;
        }

        /**
         * Sets asked.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder asked(final @Nullable String value) {
            this.asked = value;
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
         * Sets cut.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder cut(final @Nullable ReviewCut value) {
            this.cut = value;
            return this;
        }

        /**
         * Sets paged.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder paged(final @Nullable ReviewPaged value) {
            this.paged = value;
            return this;
        }

        /**
         * Sets warnings.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder warnings(final @Nullable List<String> value) {
            this.warnings = value;
            return this;
        }

        /**
         * Sets outsideSources.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder outsideSources(final @Nullable List<String> value) {
            this.outsideSources = value;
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
        public ReviewAnswer build() {
            return new ReviewAnswer(
                    this.commit,
                    Objects.requireNonNull(this.base, "base"),
                    this.baseBranch,
                    Objects.requireNonNull(this.diff, "diff"),
                    Objects.requireNonNull(this.log, "log"),
                    this.commits,
                    Objects.requireNonNull(this.files, "files"),
                    this.asked,
                    this.arrival,
                    this.cut,
                    this.paged,
                    this.warnings,
                    this.outsideSources,
                    this.runtime,
                    this.lacks,
                    this.weaker);
        }
    }
}
