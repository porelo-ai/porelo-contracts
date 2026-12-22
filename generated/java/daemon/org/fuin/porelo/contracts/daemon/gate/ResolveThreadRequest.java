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
 * The request of ResolveThread.
 *
 * @param project The member project.
 * @param repository The member repository.
 * @param name The member name.
 * @param thread The member thread.
 * @param reopen Opens the thread again instead. Default: false.
 */
public record ResolveThreadRequest(
        String project, String repository, String name, String thread, @Nullable Boolean reopen)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<ResolveThreadRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String project = members_.required("project", Shapes.TEXT);
                        final String repository = members_.required("repository", Shapes.TEXT);
                        final String name = members_.required("name", Shapes.TEXT);
                        final String thread = members_.required("thread", Shapes.TEXT);
                        final Boolean reopen = members_.optional("reopen", Shapes.TRUTH);
                        if (!members_.sound()
                                || project == null
                                || repository == null
                                || name == null
                                || thread == null) {
                            return null;
                        }
                        return new ResolveThreadRequest(project, repository, name, thread, reopen);
                    });

    /** Refuses a missing member and copies the lists. */
    public ResolveThreadRequest {
        Objects.requireNonNull(project, "project");
        Objects.requireNonNull(repository, "repository");
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(thread, "thread");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ResolveThreadRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("project", this.project);
        document.put("repository", this.repository);
        document.put("name", this.name);
        document.put("thread", this.thread);
        if (this.reopen != null) {
            document.put("reopen", this.reopen);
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
                .repository(this.repository)
                .name(this.name)
                .thread(this.thread)
                .reopen(this.reopen);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ResolveThreadRequest[project, repository, name, thread, reopen]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String project;
        private @Nullable String repository;
        private @Nullable String name;
        private @Nullable String thread;
        private @Nullable Boolean reopen;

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
         * Sets repository.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder repository(final String value) {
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
         * Sets thread.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder thread(final String value) {
            this.thread = value;
            return this;
        }

        /**
         * Sets reopen.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder reopen(final @Nullable Boolean value) {
            this.reopen = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ResolveThreadRequest build() {
            return new ResolveThreadRequest(
                    Objects.requireNonNull(this.project, "project"),
                    Objects.requireNonNull(this.repository, "repository"),
                    Objects.requireNonNull(this.name, "name"),
                    Objects.requireNonNull(this.thread, "thread"),
                    this.reopen);
        }
    }
}
