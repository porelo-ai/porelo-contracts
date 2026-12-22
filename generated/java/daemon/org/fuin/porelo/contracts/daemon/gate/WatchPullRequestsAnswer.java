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
 * The answer of WatchPullRequests.
 *
 * @param pullRequests The member pullRequests.
 * @param ended The member ended.
 * @param refused The member refused.
 * @param paged How much of a PullRequests reading or a WatchPullRequests snapshot there is when its
 *     reply holds only the first rows.
 */
public record WatchPullRequestsAnswer(
        List<HostPullRequest> pullRequests,
        List<HostPullRequest> ended,
        @Nullable List<HostPullRequestRefusal> refused,
        @Nullable PullRequestsPaged paged)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<WatchPullRequestsAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<HostPullRequest> pullRequests =
                                members_.required(
                                        "pullRequests", Shapes.list(HostPullRequest.SHAPE));
                        final List<HostPullRequest> ended =
                                members_.required("ended", Shapes.list(HostPullRequest.SHAPE));
                        final List<HostPullRequestRefusal> refused =
                                members_.optional(
                                        "refused", Shapes.list(HostPullRequestRefusal.SHAPE));
                        final PullRequestsPaged paged =
                                members_.optional("paged", PullRequestsPaged.SHAPE);
                        if (!members_.sound() || pullRequests == null || ended == null) {
                            return null;
                        }
                        return new WatchPullRequestsAnswer(pullRequests, ended, refused, paged);
                    });

    /** Refuses a missing member and copies the lists. */
    public WatchPullRequestsAnswer {
        pullRequests = List.copyOf(pullRequests);
        ended = List.copyOf(ended);
        refused = refused == null ? null : List.copyOf(refused);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<WatchPullRequestsAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("pullRequests", Shapes.each(this.pullRequests, each1 -> each1.toDocument()));
        document.put("ended", Shapes.each(this.ended, each1 -> each1.toDocument()));
        if (this.refused != null) {
            document.put("refused", Shapes.each(this.refused, each1 -> each1.toDocument()));
        }
        if (this.paged != null) {
            document.put("paged", this.paged.toDocument());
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
                .pullRequests(this.pullRequests)
                .ended(this.ended)
                .refused(this.refused)
                .paged(this.paged);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "WatchPullRequestsAnswer[pullRequests, ended, refused, paged]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<HostPullRequest> pullRequests;
        private @Nullable List<HostPullRequest> ended;
        private @Nullable List<HostPullRequestRefusal> refused;
        private @Nullable PullRequestsPaged paged;

        private Builder() {}

        /**
         * Sets pullRequests.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder pullRequests(final List<HostPullRequest> value) {
            this.pullRequests = value;
            return this;
        }

        /**
         * Sets ended.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder ended(final List<HostPullRequest> value) {
            this.ended = value;
            return this;
        }

        /**
         * Sets refused.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder refused(final @Nullable List<HostPullRequestRefusal> value) {
            this.refused = value;
            return this;
        }

        /**
         * Sets paged.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder paged(final @Nullable PullRequestsPaged value) {
            this.paged = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public WatchPullRequestsAnswer build() {
            return new WatchPullRequestsAnswer(
                    Objects.requireNonNull(this.pullRequests, "pullRequests"),
                    Objects.requireNonNull(this.ended, "ended"),
                    this.refused,
                    this.paged);
        }
    }
}
