package org.fuin.porelo.contracts.planner;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * An item that already stands under a held create's title.
 *
 * @param id The item's id, as the board names its issues and stories.
 * @param title The member title.
 * @param link The item on the tracker; absent for an item of a store that keeps no link, as a local
 *     directory.
 */
public record HeldStanding(String id, String title, @Nullable String link) implements WireRecord {

    /** How it is read. */
    public static final Shape<HeldStanding> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String id = members_.required("id", Shapes.TEXT);
                        final String title = members_.required("title", Shapes.TEXT);
                        final String link = members_.optional("link", Shapes.TEXT);
                        if (!members_.sound() || id == null || title == null) {
                            return null;
                        }
                        return new HeldStanding(id, title, link);
                    });

    /** Refuses a missing member and copies the lists. */
    public HeldStanding {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(title, "title");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<HeldStanding> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("id", this.id);
        document.put("title", this.title);
        if (this.link != null) {
            document.put("link", this.link);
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
        return new Builder().id(this.id).title(this.title).link(this.link);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "HeldStanding[id, title, link]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String id;
        private @Nullable String title;
        private @Nullable String link;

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
         * Sets link.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder link(final @Nullable String value) {
            this.link = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public HeldStanding build() {
            return new HeldStanding(
                    Objects.requireNonNull(this.id, "id"),
                    Objects.requireNonNull(this.title, "title"),
                    this.link);
        }
    }
}
