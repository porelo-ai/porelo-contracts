package org.fuin.porelo.contracts.daemon.gate;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.fuin.porelo.contracts.daemon.common.Place;
import org.jspecify.annotations.Nullable;

/**
 * The request of ReviewOpen.
 *
 * @param project The member project.
 * @param place Where a run works. Exactly one field is set; a Place with none or several is refused
 *     as InvalidParameter.
 * @param task The task whose run asks; required for pullRequest and ownPullRequest, whose side and
 *     held items are its. Absent at a gate push it is the task that pushed. The answer follows that
 *     task's recorded parts.
 */
public record ReviewOpenRequest(String project, Place place, @Nullable String task)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<ReviewOpenRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String project = members_.required("project", Shapes.TEXT);
                        final Place place = members_.required("place", Place.SHAPE);
                        final String task = members_.optional("task", Shapes.TEXT);
                        if (!members_.sound() || project == null || place == null) {
                            return null;
                        }
                        return new ReviewOpenRequest(project, place, task);
                    });

    /** Refuses a missing member and copies the lists. */
    public ReviewOpenRequest {
        Objects.requireNonNull(project, "project");
        Objects.requireNonNull(place, "place");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ReviewOpenRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("project", this.project);
        document.put("place", this.place.toDocument());
        if (this.task != null) {
            document.put("task", this.task);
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
        return new Builder().project(this.project).place(this.place).task(this.task);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ReviewOpenRequest[project, place, task]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String project;
        private @Nullable Place place;
        private @Nullable String task;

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
         * Sets place.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder place(final Place value) {
            this.place = value;
            return this;
        }

        /**
         * Sets task.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder task(final @Nullable String value) {
            this.task = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ReviewOpenRequest build() {
            return new ReviewOpenRequest(
                    Objects.requireNonNull(this.project, "project"),
                    Objects.requireNonNull(this.place, "place"),
                    this.task);
        }
    }
}
