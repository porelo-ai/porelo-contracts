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
 * The request of PushToCentral.
 *
 * @param project The member project.
 * @param repositories The member repositories.
 */
public record PushToCentralRequest(String project, @Nullable List<String> repositories)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<PushToCentralRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String project = members_.required("project", Shapes.TEXT);
                        final List<String> repositories =
                                members_.optional("repositories", Shapes.list(Shapes.TEXT));
                        if (!members_.sound() || project == null) {
                            return null;
                        }
                        return new PushToCentralRequest(project, repositories);
                    });

    /** Refuses a missing member and copies the lists. */
    public PushToCentralRequest {
        Objects.requireNonNull(project, "project");
        repositories = repositories == null ? null : List.copyOf(repositories);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PushToCentralRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("project", this.project);
        if (this.repositories != null) {
            document.put("repositories", this.repositories);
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
        return new Builder().project(this.project).repositories(this.repositories);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PushToCentralRequest[project, repositories]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String project;
        private @Nullable List<String> repositories;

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
         * Sets repositories.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder repositories(final @Nullable List<String> value) {
            this.repositories = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PushToCentralRequest build() {
            return new PushToCentralRequest(
                    Objects.requireNonNull(this.project, "project"), this.repositories);
        }
    }
}
