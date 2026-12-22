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
 * The request of Reply.
 *
 * @param project The member project.
 * @param repository The member repository.
 * @param name The member name.
 * @param commit The full commit the caller reviewed; refused as MovedSinceReview when the push
 *     moved past it.
 * @param thread The thread's id, as Comment or Comments gave it.
 * @param text The member text.
 * @param id A retry id, as for Comment.
 */
public record ReplyRequest(
        String project,
        String repository,
        String name,
        String commit,
        String thread,
        String text,
        @Nullable String id)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<ReplyRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String project = members_.required("project", Shapes.TEXT);
                        final String repository = members_.required("repository", Shapes.TEXT);
                        final String name = members_.required("name", Shapes.TEXT);
                        final String commit = members_.required("commit", Shapes.TEXT);
                        final String thread = members_.required("thread", Shapes.TEXT);
                        final String text = members_.required("text", Shapes.TEXT);
                        final String id = members_.optional("id", Shapes.TEXT);
                        if (!members_.sound()
                                || project == null
                                || repository == null
                                || name == null
                                || commit == null
                                || thread == null
                                || text == null) {
                            return null;
                        }
                        return new ReplyRequest(
                                project, repository, name, commit, thread, text, id);
                    });

    /** Refuses a missing member and copies the lists. */
    public ReplyRequest {
        Objects.requireNonNull(project, "project");
        Objects.requireNonNull(repository, "repository");
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(commit, "commit");
        Objects.requireNonNull(thread, "thread");
        Objects.requireNonNull(text, "text");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ReplyRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("project", this.project);
        document.put("repository", this.repository);
        document.put("name", this.name);
        document.put("commit", this.commit);
        document.put("thread", this.thread);
        document.put("text", this.text);
        if (this.id != null) {
            document.put("id", this.id);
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
                .commit(this.commit)
                .thread(this.thread)
                .text(this.text)
                .id(this.id);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ReplyRequest[project, repository, name, commit, thread, text, id]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String project;
        private @Nullable String repository;
        private @Nullable String name;
        private @Nullable String commit;
        private @Nullable String thread;
        private @Nullable String text;
        private @Nullable String id;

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
         * Sets commit.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder commit(final String value) {
            this.commit = value;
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
         * Sets text.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder text(final String value) {
            this.text = value;
            return this;
        }

        /**
         * Sets id.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder id(final @Nullable String value) {
            this.id = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ReplyRequest build() {
            return new ReplyRequest(
                    Objects.requireNonNull(this.project, "project"),
                    Objects.requireNonNull(this.repository, "repository"),
                    Objects.requireNonNull(this.name, "name"),
                    Objects.requireNonNull(this.commit, "commit"),
                    Objects.requireNonNull(this.thread, "thread"),
                    Objects.requireNonNull(this.text, "text"),
                    this.id);
        }
    }
}
