package org.fuin.porelo.contracts.daemon.taskcontrol;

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
 * The answer of CheckoutPullRequests.
 *
 * @param pullRequests Newest first, as the forge gives them; may be empty although cursor names a
 *     further page.
 * @param cursor The next page's cursor; absent on the last page.
 */
public record CheckoutPullRequestsAnswer(
        List<CheckoutPullRequest> pullRequests, @Nullable String cursor) implements WireRecord {

    /** How it is read. */
    public static final Shape<CheckoutPullRequestsAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<CheckoutPullRequest> pullRequests =
                                members_.required(
                                        "pullRequests", Shapes.list(CheckoutPullRequest.SHAPE));
                        final String cursor = members_.optional("cursor", Shapes.TEXT);
                        if (!members_.sound() || pullRequests == null) {
                            return null;
                        }
                        return new CheckoutPullRequestsAnswer(pullRequests, cursor);
                    });

    /** Refuses a missing member and copies the lists. */
    public CheckoutPullRequestsAnswer {
        pullRequests = List.copyOf(pullRequests);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<CheckoutPullRequestsAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("pullRequests", Shapes.each(this.pullRequests, each1 -> each1.toDocument()));
        if (this.cursor != null) {
            document.put("cursor", this.cursor);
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
        return new Builder().pullRequests(this.pullRequests).cursor(this.cursor);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "CheckoutPullRequestsAnswer[pullRequests, cursor]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<CheckoutPullRequest> pullRequests;
        private @Nullable String cursor;

        private Builder() {}

        /**
         * Sets pullRequests.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder pullRequests(final List<CheckoutPullRequest> value) {
            this.pullRequests = value;
            return this;
        }

        /**
         * Sets cursor.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder cursor(final @Nullable String value) {
            this.cursor = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public CheckoutPullRequestsAnswer build() {
            return new CheckoutPullRequestsAnswer(
                    Objects.requireNonNull(this.pullRequests, "pullRequests"), this.cursor);
        }
    }
}
