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
 * The request of PullRequestsPage.
 *
 * @param project The member project.
 * @param reading PullRequests.paged.reading or WatchPullRequests.paged.reading.
 * @param from paged.next, or a page's next. A position at or past the reading's last row, or below
 *     0, answers InvalidParameter naming from.
 */
public record PullRequestsPageRequest(String project, String reading, long from)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<PullRequestsPageRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String project = members_.required("project", Shapes.TEXT);
                        final String reading = members_.required("reading", Shapes.TEXT);
                        final Long from = members_.required("from", Shapes.WHOLE);
                        if (!members_.sound()
                                || project == null
                                || reading == null
                                || from == null) {
                            return null;
                        }
                        return new PullRequestsPageRequest(project, reading, from);
                    });

    /** Refuses a missing member and copies the lists. */
    public PullRequestsPageRequest {
        Objects.requireNonNull(project, "project");
        Objects.requireNonNull(reading, "reading");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PullRequestsPageRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("project", this.project);
        document.put("reading", this.reading);
        document.put("from", this.from);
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
        return new Builder().project(this.project).reading(this.reading).from(this.from);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PullRequestsPageRequest[project, reading, from]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String project;
        private @Nullable String reading;
        private @Nullable Long from;

        private Builder() {}

        /**
         * Sets project.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder project(final String value) {
            this.project = value;
            return this;
        }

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
         * Sets from.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder from(final long value) {
            this.from = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PullRequestsPageRequest build() {
            return new PullRequestsPageRequest(
                    Objects.requireNonNull(this.project, "project"),
                    Objects.requireNonNull(this.reading, "reading"),
                    Objects.requireNonNull(this.from, "from"));
        }
    }
}
