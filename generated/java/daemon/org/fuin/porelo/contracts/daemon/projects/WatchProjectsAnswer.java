package org.fuin.porelo.contracts.daemon.projects;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.fuin.porelo.contracts.daemon.common.Project;
import org.jspecify.annotations.Nullable;

/**
 * The answer of WatchProjects.
 *
 * @param projects The member projects.
 */
public record WatchProjectsAnswer(List<Project> projects) implements WireRecord {

    /** How it is read. */
    public static final Shape<WatchProjectsAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<Project> projects =
                                members_.required("projects", Shapes.list(Project.SHAPE));
                        if (!members_.sound() || projects == null) {
                            return null;
                        }
                        return new WatchProjectsAnswer(projects);
                    });

    /** Refuses a missing member and copies the lists. */
    public WatchProjectsAnswer {
        projects = List.copyOf(projects);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<WatchProjectsAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("projects", Shapes.each(this.projects, each1 -> each1.toDocument()));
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
        return new Builder().projects(this.projects);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "WatchProjectsAnswer[projects]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<Project> projects;

        private Builder() {}

        /**
         * Sets projects.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder projects(final List<Project> value) {
            this.projects = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public WatchProjectsAnswer build() {
            return new WatchProjectsAnswer(Objects.requireNonNull(this.projects, "projects"));
        }
    }
}
