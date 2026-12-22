package org.fuin.porelo.contracts.daemon.gate;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * How much of a PullRequests reading or a WatchPullRequests snapshot there is when its reply holds
 * only the first rows.
 *
 * @param reading Names the reading, which the daemon keeps ten minutes for PullRequestsPage: 32
 *     lowercase hexadecimal digits.
 * @param pullRequests How many rows the reading holds in pullRequests and in ended.
 * @param ended The member ended.
 * @param next Where the next page starts, as PullRequestsPage.from.
 */
public record PullRequestsPaged(String reading, long pullRequests, long ended, long next)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<PullRequestsPaged> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String reading = members_.required("reading", Shapes.TEXT);
                        final Long pullRequests = members_.required("pullRequests", Shapes.WHOLE);
                        final Long ended = members_.required("ended", Shapes.WHOLE);
                        final Long next = members_.required("next", Shapes.WHOLE);
                        if (!members_.sound()
                                || reading == null
                                || pullRequests == null
                                || ended == null
                                || next == null) {
                            return null;
                        }
                        return new PullRequestsPaged(reading, pullRequests, ended, next);
                    });

    /** Refuses a missing member and copies the lists. */
    public PullRequestsPaged {
        Objects.requireNonNull(reading, "reading");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PullRequestsPaged> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("reading", this.reading);
        document.put("pullRequests", this.pullRequests);
        document.put("ended", this.ended);
        document.put("next", this.next);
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
                .reading(this.reading)
                .pullRequests(this.pullRequests)
                .ended(this.ended)
                .next(this.next);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PullRequestsPaged[reading, pullRequests, ended, next]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String reading;
        private @Nullable Long pullRequests;
        private @Nullable Long ended;
        private @Nullable Long next;

        private Builder() {}

        /**
         * Sets reading.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder reading(final String value) {
            this.reading = value;
            return this;
        }

        /**
         * Sets pullRequests.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder pullRequests(final long value) {
            this.pullRequests = value;
            return this;
        }

        /**
         * Sets ended.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder ended(final long value) {
            this.ended = value;
            return this;
        }

        /**
         * Sets next.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder next(final long value) {
            this.next = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PullRequestsPaged build() {
            return new PullRequestsPaged(
                    Objects.requireNonNull(this.reading, "reading"),
                    Objects.requireNonNull(this.pullRequests, "pullRequests"),
                    Objects.requireNonNull(this.ended, "ended"),
                    Objects.requireNonNull(this.next, "next"));
        }
    }
}
