package org.fuin.porelo.contracts.daemon.taskcontrol;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The directory of the host a person had mounted into a task, or that there is none.
 *
 * @param path Its absolute path on the machine the task runs on; "" when the task has none.
 * @param place Where it stands in the task, an absolute path in its container. Absent when the task
 *     has none.
 * @param accepted UTC, when the person accepted the reminder. Absent when the task has none.
 */
public record MountedDirectory(String path, @Nullable String place, @Nullable String accepted)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<MountedDirectory> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String path = members_.required("path", Shapes.TEXT);
                        final String place = members_.optional("place", Shapes.TEXT);
                        final String accepted = members_.optional("accepted", Shapes.TEXT);
                        if (!members_.sound() || path == null) {
                            return null;
                        }
                        return new MountedDirectory(path, place, accepted);
                    });

    /** Refuses a missing member and copies the lists. */
    public MountedDirectory {
        Objects.requireNonNull(path, "path");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<MountedDirectory> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("path", this.path);
        if (this.place != null) {
            document.put("place", this.place);
        }
        if (this.accepted != null) {
            document.put("accepted", this.accepted);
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
        return new Builder().path(this.path).place(this.place).accepted(this.accepted);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "MountedDirectory[path, place, accepted]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String path;
        private @Nullable String place;
        private @Nullable String accepted;

        private Builder() {}

        /**
         * Sets path.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder path(final String value) {
            this.path = value;
            return this;
        }

        /**
         * Sets place.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder place(final @Nullable String value) {
            this.place = value;
            return this;
        }

        /**
         * Sets accepted.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder accepted(final @Nullable String value) {
            this.accepted = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public MountedDirectory build() {
            return new MountedDirectory(
                    Objects.requireNonNull(this.path, "path"), this.place, this.accepted);
        }
    }
}
