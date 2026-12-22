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
 * An installed agent binary that never runs: either an earlier location holds one of the same file
 * name, or another binary claimed the same declared name first.
 *
 * @param path The binary that is installed and not in use.
 * @param usedInstead The one that runs instead. Locations are searched most specific first - the
 *     operator's own directory, then the packaged one - so this is a rule and not an accident of
 *     scan order.
 */
public record ShadowedAgent(String path, String usedInstead) implements WireRecord {

    /** How it is read. */
    public static final Shape<ShadowedAgent> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String path = members_.required("path", Shapes.TEXT);
                        final String usedInstead = members_.required("usedInstead", Shapes.TEXT);
                        if (!members_.sound() || path == null || usedInstead == null) {
                            return null;
                        }
                        return new ShadowedAgent(path, usedInstead);
                    });

    /** Refuses a missing member and copies the lists. */
    public ShadowedAgent {
        Objects.requireNonNull(path, "path");
        Objects.requireNonNull(usedInstead, "usedInstead");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ShadowedAgent> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("path", this.path);
        document.put("usedInstead", this.usedInstead);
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
        return new Builder().path(this.path).usedInstead(this.usedInstead);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ShadowedAgent[path, usedInstead]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String path;
        private @Nullable String usedInstead;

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
         * Sets usedInstead.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder usedInstead(final String value) {
            this.usedInstead = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ShadowedAgent build() {
            return new ShadowedAgent(
                    Objects.requireNonNull(this.path, "path"),
                    Objects.requireNonNull(this.usedInstead, "usedInstead"));
        }
    }
}
