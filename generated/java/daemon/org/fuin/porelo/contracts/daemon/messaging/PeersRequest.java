package org.fuin.porelo.contracts.daemon.messaging;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The request of Peers.
 *
 * @param task Container name of the task.
 * @param project The project's name, as the other project methods take it. Its verified project.yml
 *     is where the peers are declared. It must be the task's own project, whose decisions each peer
 *     is answered with; another is refused as InvalidParameter naming project.
 */
public record PeersRequest(String task, String project) implements WireRecord {

    /** How it is read. */
    public static final Shape<PeersRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String task = members_.required("task", Shapes.TEXT);
                        final String project = members_.required("project", Shapes.TEXT);
                        if (!members_.sound() || task == null || project == null) {
                            return null;
                        }
                        return new PeersRequest(task, project);
                    });

    /** Refuses a missing member and copies the lists. */
    public PeersRequest {
        Objects.requireNonNull(task, "task");
        Objects.requireNonNull(project, "project");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PeersRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("task", this.task);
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
        return new Builder().task(this.task).project(this.project);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PeersRequest[task, project]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String task;
        private @Nullable String project;

        private Builder() {}

        /**
         * Sets task.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder task(final String value) {
            this.task = value;
            return this;
        }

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
        public PeersRequest build() {
            return new PeersRequest(
                    Objects.requireNonNull(this.task, "task"),
                    Objects.requireNonNull(this.project, "project"));
        }
    }
}
