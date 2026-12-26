package org.fuin.porelo.contracts.planner;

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
 * The new story's id, its issues' ids - the new ones in the idea's order, or the existing ones in
 * the order named - the board's revision after the save and the new versions of what it changed.
 *
 * @param id A story's identifier, as the project's tracker or its local store names it, such as
 *     `web#502` or `NOMBA-123456`: a letter or digit first, then letters, digits, `.`, `_`, `#` and
 *     `-`, without `..`, at most 128 characters. Only the store knows its form, so a reader
 *     compares it as a whole and takes nothing out of it; the order is its `sortKey`, the short
 *     form to show its `shortName`.
 * @param issues The member issues.
 * @param revision The store's revision the answer was read at; opaque to the window, which compares
 *     it only for equality. At most 200 printable characters without spaces, however many
 *     repositories the project has, since the window sends it back as the `Last-Event-ID` header.
 * @param versions The new version of each item a write changed, by item id, read from the board the
 *     save left, in the form `seen` takes: the items the write targets, any item it made, and every
 *     story that held or now holds an issue it wrote, so a next write that changes such a story's
 *     list finds its version here. A caller sends its next write's `seen` from it and needs no read
 *     between two writes. An item the board no longer holds as one item is left out. If the
 *     read-back fails, items whose new versions are unknown are left out. A write that changes
 *     nothing answers its targets' current versions. The keys are the planner's own item ids, so no
 *     pattern is repeated for them here and an agent's tool takes the answer whole.
 */
public record StoryAdded(
        String id, List<String> issues, String revision, Map<String, String> versions)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<StoryAdded> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String id = members_.required("id", Shapes.TEXT);
                        final List<String> issues =
                                members_.required("issues", Shapes.list(Shapes.TEXT));
                        final String revision = members_.required("revision", Shapes.TEXT);
                        final Map<String, String> versions =
                                members_.required("versions", Shapes.map(Shapes.TEXT));
                        if (!members_.sound()
                                || id == null
                                || issues == null
                                || revision == null
                                || versions == null) {
                            return null;
                        }
                        return new StoryAdded(id, issues, revision, versions);
                    });

    /** Refuses a missing member and copies the lists. */
    public StoryAdded {
        Objects.requireNonNull(id, "id");
        issues = List.copyOf(issues);
        Objects.requireNonNull(revision, "revision");
        versions = Shapes.copy(versions);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<StoryAdded> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("id", this.id);
        document.put("issues", this.issues);
        document.put("revision", this.revision);
        document.put("versions", this.versions);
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
                .id(this.id)
                .issues(this.issues)
                .revision(this.revision)
                .versions(this.versions);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "StoryAdded[id, issues, revision, versions]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String id;
        private @Nullable List<String> issues;
        private @Nullable String revision;
        private @Nullable Map<String, String> versions;

        private Builder() {}

        /**
         * Sets id.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder id(final String value) {
            this.id = value;
            return this;
        }

        /**
         * Sets issues.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder issues(final List<String> value) {
            this.issues = value;
            return this;
        }

        /**
         * Sets revision.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder revision(final String value) {
            this.revision = value;
            return this;
        }

        /**
         * Sets versions.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder versions(final Map<String, String> value) {
            this.versions = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public StoryAdded build() {
            return new StoryAdded(
                    Objects.requireNonNull(this.id, "id"),
                    Objects.requireNonNull(this.issues, "issues"),
                    Objects.requireNonNull(this.revision, "revision"),
                    Objects.requireNonNull(this.versions, "versions"));
        }
    }
}
