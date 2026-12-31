package org.fuin.porelo.contracts.daemon.taskfiles;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * One file or folder in a folder of a task. Its name is the agent's: show it as text, never as
 * markup, a command or a path of the person's machine, and make characters nobody sees visible,
 * such as those that turn the direction of writing.
 *
 * @param name Its name; what is no valid text and each control character in it is replaced by
 *     U+FFFD.
 * @param path Its absolute path in the container, to ask with. Absent where a character of the name
 *     was replaced: shown, not to be chosen.
 * @param folder Whether it opens as a folder; true for a link that leads to one.
 * @param link Whether it is a link.
 * @param readable Whether it can be opened, as a folder, or taken out, as a file. False for a link
 *     that leads nowhere, for a pipe, a socket or a device, and for what the daemon cannot read.
 * @param bytes A plain file's size, through a link the size of the file it leads to. Absent for
 *     everything else.
 */
public record TaskFileEntry(
        String name,
        @Nullable String path,
        boolean folder,
        boolean link,
        boolean readable,
        @Nullable Long bytes)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<TaskFileEntry> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String name = members_.required("name", Shapes.TEXT);
                        final String path = members_.optional("path", Shapes.TEXT);
                        final Boolean folder = members_.required("folder", Shapes.TRUTH);
                        final Boolean link = members_.required("link", Shapes.TRUTH);
                        final Boolean readable = members_.required("readable", Shapes.TRUTH);
                        final Long bytes = members_.optional("bytes", Shapes.WHOLE);
                        if (!members_.sound()
                                || name == null
                                || folder == null
                                || link == null
                                || readable == null) {
                            return null;
                        }
                        return new TaskFileEntry(name, path, folder, link, readable, bytes);
                    });

    /** Refuses a missing member and copies the lists. */
    public TaskFileEntry {
        Objects.requireNonNull(name, "name");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<TaskFileEntry> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("name", this.name);
        if (this.path != null) {
            document.put("path", this.path);
        }
        document.put("folder", this.folder);
        document.put("link", this.link);
        document.put("readable", this.readable);
        if (this.bytes != null) {
            document.put("bytes", this.bytes);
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
                .name(this.name)
                .path(this.path)
                .folder(this.folder)
                .link(this.link)
                .readable(this.readable)
                .bytes(this.bytes);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "TaskFileEntry[name, path, folder, link, readable, bytes]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String name;
        private @Nullable String path;
        private @Nullable Boolean folder;
        private @Nullable Boolean link;
        private @Nullable Boolean readable;
        private @Nullable Long bytes;

        private Builder() {}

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
         * Sets path.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder path(final @Nullable String value) {
            this.path = value;
            return this;
        }

        /**
         * Sets folder.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder folder(final boolean value) {
            this.folder = value;
            return this;
        }

        /**
         * Sets link.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder link(final boolean value) {
            this.link = value;
            return this;
        }

        /**
         * Sets readable.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder readable(final boolean value) {
            this.readable = value;
            return this;
        }

        /**
         * Sets bytes.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder bytes(final @Nullable Long value) {
            this.bytes = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public TaskFileEntry build() {
            return new TaskFileEntry(
                    Objects.requireNonNull(this.name, "name"),
                    this.path,
                    Objects.requireNonNull(this.folder, "folder"),
                    Objects.requireNonNull(this.link, "link"),
                    Objects.requireNonNull(this.readable, "readable"),
                    this.bytes);
        }
    }
}
