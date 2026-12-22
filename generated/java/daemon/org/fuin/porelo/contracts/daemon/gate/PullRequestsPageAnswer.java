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
 * The answer of PullRequestsPage.
 *
 * @param pullRequests The member pullRequests.
 * @param ended The member ended.
 * @param next Where the next page starts; absent when this page ends the reading.
 */
public record PullRequestsPageAnswer(
        List<HostPullRequest> pullRequests, List<HostPullRequest> ended, @Nullable Long next)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<PullRequestsPageAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<HostPullRequest> pullRequests =
                                members_.required(
                                        "pullRequests", Shapes.list(HostPullRequest.SHAPE));
                        final List<HostPullRequest> ended =
                                members_.required("ended", Shapes.list(HostPullRequest.SHAPE));
                        final Long next = members_.optional("next", Shapes.WHOLE);
                        if (!members_.sound() || pullRequests == null || ended == null) {
                            return null;
                        }
                        return new PullRequestsPageAnswer(pullRequests, ended, next);
                    });

    /** Refuses a missing member and copies the lists. */
    public PullRequestsPageAnswer {
        pullRequests = List.copyOf(pullRequests);
        ended = List.copyOf(ended);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PullRequestsPageAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("pullRequests", Shapes.each(this.pullRequests, each1 -> each1.toDocument()));
        document.put("ended", Shapes.each(this.ended, each1 -> each1.toDocument()));
        if (this.next != null) {
            document.put("next", this.next);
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
        return new Builder().pullRequests(this.pullRequests).ended(this.ended).next(this.next);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PullRequestsPageAnswer[pullRequests, ended, next]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<HostPullRequest> pullRequests;
        private @Nullable List<HostPullRequest> ended;
        private @Nullable Long next;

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
         * Sets next.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder next(final @Nullable Long value) {
            this.next = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PullRequestsPageAnswer build() {
            return new PullRequestsPageAnswer(
                    Objects.requireNonNull(this.pullRequests, "pullRequests"),
                    Objects.requireNonNull(this.ended, "ended"),
                    this.next);
        }
    }
}
