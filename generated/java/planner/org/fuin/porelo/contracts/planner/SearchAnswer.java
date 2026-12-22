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
 * The items whose title or text holds every word searched for.
 *
 * @param revision The store's revision the answer was read at; opaque to the window, which compares
 *     it only for equality. At most 200 printable characters without spaces, however many
 *     repositories the project has, since the window sends it back as the `Last-Event-ID` header.
 * @param matches The member matches.
 * @param more The member more.
 * @param next The next page cursor, or null when the selection is complete.
 */
public record SearchAnswer(
        String revision, List<SearchMatch> matches, boolean more, @Nullable String next)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<SearchAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String revision = members_.required("revision", Shapes.TEXT);
                        final List<SearchMatch> matches =
                                members_.required("matches", Shapes.list(SearchMatch.SHAPE));
                        final Boolean more = members_.required("more", Shapes.TRUTH);
                        final String next = members_.nullable("next", Shapes.TEXT);
                        if (!members_.sound()
                                || revision == null
                                || matches == null
                                || more == null) {
                            return null;
                        }
                        return new SearchAnswer(revision, matches, more, next);
                    });

    /** Refuses a missing member and copies the lists. */
    public SearchAnswer {
        Objects.requireNonNull(revision, "revision");
        matches = List.copyOf(matches);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<SearchAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("revision", this.revision);
        document.put("matches", Shapes.each(this.matches, each1 -> each1.toDocument()));
        document.put("more", this.more);
        document.put("next", this.next);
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
                .revision(this.revision)
                .matches(this.matches)
                .more(this.more)
                .next(this.next);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "SearchAnswer[revision, matches, more, next]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String revision;
        private @Nullable List<SearchMatch> matches;
        private @Nullable Boolean more;
        private @Nullable String next;

        private Builder() {}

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
         * Sets matches.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder matches(final List<SearchMatch> value) {
            this.matches = value;
            return this;
        }

        /**
         * Sets more.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder more(final boolean value) {
            this.more = value;
            return this;
        }

        /**
         * Sets next.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder next(final @Nullable String value) {
            this.next = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public SearchAnswer build() {
            return new SearchAnswer(
                    Objects.requireNonNull(this.revision, "revision"),
                    Objects.requireNonNull(this.matches, "matches"),
                    Objects.requireNonNull(this.more, "more"),
                    this.next);
        }
    }
}
