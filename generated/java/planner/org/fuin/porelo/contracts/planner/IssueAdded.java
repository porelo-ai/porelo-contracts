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
 * The new issue's id, the board's revision after the save and the new versions of the issue and its
 * named story.
 *
 * @param id An issue's identifier, as the project's tracker or its local store names it, such as
 *     `web#502` or `NOMBA-123456`: a letter or digit first, then letters, digits, `.`, `_`, `#` and
 *     `-`, without `..`, at most 128 characters. Only the store knows its form, so a reader
 *     compares it as a whole and takes nothing out of it; the order is its `sortKey`, the short
 *     form to show its `shortName`.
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
 * @param raised The stories raised with the new issue in the same save; absent when none was.
 */
public record IssueAdded(
        String id, String revision, Map<String, String> versions, @Nullable List<String> raised)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<IssueAdded> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String id = members_.required("id", Shapes.TEXT);
                        final String revision = members_.required("revision", Shapes.TEXT);
                        final Map<String, String> versions =
                                members_.required("versions", Shapes.map(Shapes.TEXT));
                        final List<String> raised =
                                members_.optional("raised", Shapes.list(Shapes.TEXT));
                        if (!members_.sound()
                                || id == null
                                || revision == null
                                || versions == null) {
                            return null;
                        }
                        return new IssueAdded(id, revision, versions, raised);
                    });

    /** Refuses a missing member and copies the lists. */
    public IssueAdded {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(revision, "revision");
        versions = Shapes.copy(versions);
        raised = raised == null ? null : List.copyOf(raised);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<IssueAdded> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("id", this.id);
        document.put("revision", this.revision);
        document.put("versions", this.versions);
        if (this.raised != null) {
            document.put("raised", this.raised);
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
                .id(this.id)
                .revision(this.revision)
                .versions(this.versions)
                .raised(this.raised);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "IssueAdded[id, revision, versions, raised]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String id;
        private @Nullable String revision;
        private @Nullable Map<String, String> versions;
        private @Nullable List<String> raised;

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
         * Sets raised.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder raised(final @Nullable List<String> value) {
            this.raised = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public IssueAdded build() {
            return new IssueAdded(
                    Objects.requireNonNull(this.id, "id"),
                    Objects.requireNonNull(this.revision, "revision"),
                    Objects.requireNonNull(this.versions, "versions"),
                    this.raised);
        }
    }
}
