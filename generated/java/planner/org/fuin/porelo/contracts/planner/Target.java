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
 * An item a write changes, with the version it stands at.
 *
 * @param id An issue's or a story's id.
 * @param version An item's own stored edit basis, opaque to the window, which compares it only for
 *     equality: two equal versions of one item mean its own stored state is unchanged. A value it
 *     takes from another item, such as a sub-issue's inherited worker or a story's state its issues
 *     give, is not part of it; neither is a comment or another item's change. 40 or 64 lower-case
 *     hexadecimal characters: a store gives a SHA-256 of the item's own stored state.
 */
public record Target(String id, String version) implements WireRecord {

    /** How it is read. */
    public static final Shape<Target> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String id = members_.required("id", Shapes.TEXT);
                        final String version = members_.required("version", Shapes.TEXT);
                        if (!members_.sound() || id == null || version == null) {
                            return null;
                        }
                        return new Target(id, version);
                    });

    /** Refuses a missing member and copies the lists. */
    public Target {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(version, "version");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<Target> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("id", this.id);
        document.put("version", this.version);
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
        return new Builder().id(this.id).version(this.version);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "Target[id, version]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String id;
        private @Nullable String version;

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
         * Sets version.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder version(final String value) {
            this.version = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public Target build() {
            return new Target(
                    Objects.requireNonNull(this.id, "id"),
                    Objects.requireNonNull(this.version, "version"));
        }
    }
}
