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
 * One matching story or issue and where its words were found.
 *
 * @param id The member id.
 * @param kind The member kind.
 * @param title The member title.
 * @param state The member state.
 * @param found Where the words were found, `title`, a part's name or `text` (a text that cannot be
 *     split, or words outside every part), each once.
 */
public record SearchMatch(String id, String kind, String title, String state, List<String> found)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<SearchMatch> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String id = members_.required("id", Shapes.TEXT);
                        final String kind = members_.required("kind", Shapes.TEXT);
                        final String title = members_.required("title", Shapes.TEXT);
                        final String state = members_.required("state", Shapes.TEXT);
                        final List<String> found =
                                members_.required("found", Shapes.list(Shapes.TEXT));
                        if (!members_.sound()
                                || id == null
                                || kind == null
                                || title == null
                                || state == null
                                || found == null) {
                            return null;
                        }
                        return new SearchMatch(id, kind, title, state, found);
                    });

    /** Refuses a missing member and copies the lists. */
    public SearchMatch {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(kind, "kind");
        Objects.requireNonNull(title, "title");
        Objects.requireNonNull(state, "state");
        found = List.copyOf(found);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<SearchMatch> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("id", this.id);
        document.put("kind", this.kind);
        document.put("title", this.title);
        document.put("state", this.state);
        document.put("found", this.found);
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
                .kind(this.kind)
                .title(this.title)
                .state(this.state)
                .found(this.found);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "SearchMatch[id, kind, title, state, found]";
    }

    /** The words {@code kind} has today; a reader passes over one it does not know. */
    public static final class KindWords {
        /** STORY. */
        public static final String STORY = "STORY";

        /** ISSUE. */
        public static final String ISSUE = "ISSUE";

        private KindWords() {
            throw new UnsupportedOperationException("Utility class");
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String id;
        private @Nullable String kind;
        private @Nullable String title;
        private @Nullable String state;
        private @Nullable List<String> found;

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
         * Sets kind.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder kind(final String value) {
            this.kind = value;
            return this;
        }

        /**
         * Sets title.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder title(final String value) {
            this.title = value;
            return this;
        }

        /**
         * Sets state.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder state(final String value) {
            this.state = value;
            return this;
        }

        /**
         * Sets found.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder found(final List<String> value) {
            this.found = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public SearchMatch build() {
            return new SearchMatch(
                    Objects.requireNonNull(this.id, "id"),
                    Objects.requireNonNull(this.kind, "kind"),
                    Objects.requireNonNull(this.title, "title"),
                    Objects.requireNonNull(this.state, "state"),
                    Objects.requireNonNull(this.found, "found"));
        }
    }
}
