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
 * The request of WatchPullRequests.
 *
 * @param project The member project.
 */
public record WatchPullRequestsRequest(String project) implements WireRecord {

    /** How it is read. */
    public static final Shape<WatchPullRequestsRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String project = members_.required("project", Shapes.TEXT);
                        if (!members_.sound() || project == null) {
                            return null;
                        }
                        return new WatchPullRequestsRequest(project);
                    });

    /** Refuses a missing member and copies the lists. */
    public WatchPullRequestsRequest {
        Objects.requireNonNull(project, "project");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<WatchPullRequestsRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("project", this.project);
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
        return new Builder().project(this.project);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "WatchPullRequestsRequest[project]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String project;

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
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public WatchPullRequestsRequest build() {
            return new WatchPullRequestsRequest(Objects.requireNonNull(this.project, "project"));
        }
    }
}
