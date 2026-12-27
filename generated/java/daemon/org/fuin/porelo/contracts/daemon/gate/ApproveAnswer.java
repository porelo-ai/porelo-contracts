package org.fuin.porelo.contracts.daemon.gate;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.fuin.porelo.contracts.daemon.common.SourcePush;
import org.jspecify.annotations.Nullable;

/**
 * The answer of Approve.
 *
 * @param forwarded The push's name.
 * @param branch The branch that holds the work now, at the forge or in the checkout.
 * @param pullRequest Address of the new or reused pull request on the host's forge; absent
 *     elsewhere.
 * @param endUnkept The push went, but its end could not be kept for the task that pushed it: a
 *     sentence for a person, saying so. Absent when the end was kept or there was none to keep.
 * @param sources For a task with sources: what each got, by directory. They get theirs before the
 *     checkout's own repository, and only once it would take the work: after MovedSinceReview no
 *     source got anything, and after BranchExists only where the branch was made while the sources
 *     got theirs. The checkout's own repository gets the work as forwarded and branch say; the
 *     checkout Porelo made at this task's start goes nowhere itself, and both are "". Absent in an
 *     offline project, where no source gets anything, and for work whose target is a checkout: its
 *     subtrees' directories go into it with the rest, and none of their repositories gets anything.
 * @param outsideSources In the checkout Porelo made at this task's start, the changed files that
 *     lie in no source's directory, which no repository gets. Absent when there are none, and for
 *     work whose target is a checkout, which gets every file.
 */
public record ApproveAnswer(
        String forwarded,
        String branch,
        @Nullable String pullRequest,
        @Nullable String endUnkept,
        @Nullable List<SourcePush> sources,
        @Nullable List<String> outsideSources)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<ApproveAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String forwarded = members_.required("forwarded", Shapes.TEXT);
                        final String branch = members_.required("branch", Shapes.TEXT);
                        final String pullRequest = members_.optional("pullRequest", Shapes.TEXT);
                        final String endUnkept = members_.optional("endUnkept", Shapes.TEXT);
                        final List<SourcePush> sources =
                                members_.optional("sources", Shapes.list(SourcePush.SHAPE));
                        final List<String> outsideSources =
                                members_.optional("outsideSources", Shapes.list(Shapes.TEXT));
                        if (!members_.sound() || forwarded == null || branch == null) {
                            return null;
                        }
                        return new ApproveAnswer(
                                forwarded, branch, pullRequest, endUnkept, sources, outsideSources);
                    });

    /** Refuses a missing member and copies the lists. */
    public ApproveAnswer {
        Objects.requireNonNull(forwarded, "forwarded");
        Objects.requireNonNull(branch, "branch");
        sources = sources == null ? null : List.copyOf(sources);
        outsideSources = outsideSources == null ? null : List.copyOf(outsideSources);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ApproveAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("forwarded", this.forwarded);
        document.put("branch", this.branch);
        if (this.pullRequest != null) {
            document.put("pullRequest", this.pullRequest);
        }
        if (this.endUnkept != null) {
            document.put("endUnkept", this.endUnkept);
        }
        if (this.sources != null) {
            document.put("sources", Shapes.each(this.sources, each1 -> each1.toDocument()));
        }
        if (this.outsideSources != null) {
            document.put("outsideSources", this.outsideSources);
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
                .forwarded(this.forwarded)
                .branch(this.branch)
                .pullRequest(this.pullRequest)
                .endUnkept(this.endUnkept)
                .sources(this.sources)
                .outsideSources(this.outsideSources);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ApproveAnswer[forwarded, branch, pullRequest, endUnkept, sources, outsideSources]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String forwarded;
        private @Nullable String branch;
        private @Nullable String pullRequest;
        private @Nullable String endUnkept;
        private @Nullable List<SourcePush> sources;
        private @Nullable List<String> outsideSources;

        private Builder() {}

        /**
         * Sets forwarded.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder forwarded(final String value) {
            this.forwarded = value;
            return this;
        }

        /**
         * Sets branch.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder branch(final String value) {
            this.branch = value;
            return this;
        }

        /**
         * Sets pullRequest.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder pullRequest(final @Nullable String value) {
            this.pullRequest = value;
            return this;
        }

        /**
         * Sets endUnkept.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder endUnkept(final @Nullable String value) {
            this.endUnkept = value;
            return this;
        }

        /**
         * Sets sources.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder sources(final @Nullable List<SourcePush> value) {
            this.sources = value;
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
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ApproveAnswer build() {
            return new ApproveAnswer(
                    Objects.requireNonNull(this.forwarded, "forwarded"),
                    Objects.requireNonNull(this.branch, "branch"),
                    this.pullRequest,
                    this.endUnkept,
                    this.sources,
                    this.outsideSources);
        }
    }
}
