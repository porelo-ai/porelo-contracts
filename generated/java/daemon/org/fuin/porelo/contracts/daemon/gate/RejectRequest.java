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
 * The request of Reject.
 *
 * @param project The member project.
 * @param upstream The member upstream.
 * @param repository The member repository.
 * @param name The member name.
 * @param reviewed The full lowercase 40- or 64-digit commit the person reviewed, as Review.commit
 *     answers it. Only it is discarded: refused as NewerPushWaits when the push is no longer that
 *     commit, so what goes is what was read.
 * @param reason The member reason.
 * @param force The member force.
 */
public record RejectRequest(
        String project,
        @Nullable String upstream,
        @Nullable String repository,
        String name,
        String reviewed,
        @Nullable String reason,
        @Nullable Boolean force)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<RejectRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String project = members_.required("project", Shapes.TEXT);
                        final String upstream = members_.optional("upstream", Shapes.TEXT);
                        final String repository = members_.optional("repository", Shapes.TEXT);
                        final String name = members_.required("name", Shapes.TEXT);
                        final String reviewed = members_.required("reviewed", Shapes.TEXT);
                        final String reason = members_.optional("reason", Shapes.TEXT);
                        final Boolean force = members_.optional("force", Shapes.TRUTH);
                        if (!members_.sound()
                                || project == null
                                || name == null
                                || reviewed == null) {
                            return null;
                        }
                        return new RejectRequest(
                                project, upstream, repository, name, reviewed, reason, force);
                    });

    /** Refuses a missing member and copies the lists. */
    public RejectRequest {
        Objects.requireNonNull(project, "project");
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(reviewed, "reviewed");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<RejectRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("project", this.project);
        if (this.upstream != null) {
            document.put("upstream", this.upstream);
        }
        if (this.repository != null) {
            document.put("repository", this.repository);
        }
        document.put("name", this.name);
        document.put("reviewed", this.reviewed);
        if (this.reason != null) {
            document.put("reason", this.reason);
        }
        if (this.force != null) {
            document.put("force", this.force);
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
                .project(this.project)
                .upstream(this.upstream)
                .repository(this.repository)
                .name(this.name)
                .reviewed(this.reviewed)
                .reason(this.reason)
                .force(this.force);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "RejectRequest[project, upstream, repository, name, reviewed, reason, force]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String project;
        private @Nullable String upstream;
        private @Nullable String repository;
        private @Nullable String name;
        private @Nullable String reviewed;
        private @Nullable String reason;
        private @Nullable Boolean force;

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
         * Sets upstream.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder upstream(final @Nullable String value) {
            this.upstream = value;
            return this;
        }

        /**
         * Sets repository.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder repository(final @Nullable String value) {
            this.repository = value;
            return this;
        }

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
         * Sets reviewed.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder reviewed(final String value) {
            this.reviewed = value;
            return this;
        }

        /**
         * Sets reason.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder reason(final @Nullable String value) {
            this.reason = value;
            return this;
        }

        /**
         * Sets force.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder force(final @Nullable Boolean value) {
            this.force = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public RejectRequest build() {
            return new RejectRequest(
                    Objects.requireNonNull(this.project, "project"),
                    this.upstream,
                    this.repository,
                    Objects.requireNonNull(this.name, "name"),
                    Objects.requireNonNull(this.reviewed, "reviewed"),
                    this.reason,
                    this.force);
        }
    }
}
