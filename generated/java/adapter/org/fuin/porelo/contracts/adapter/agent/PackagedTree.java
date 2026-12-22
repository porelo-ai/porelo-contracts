package org.fuin.porelo.contracts.adapter.agent;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * A directory an agent ships inside its own package, copied into the image rather than downloaded.
 *
 * @param source Path on the host, installed there by the agent's own package: absolute, or relative
 *     to the directory the agent's binary is in, never with "..". A directory, or a .tar.gz of one.
 * @param target Absolute path inside the image, of letters, digits, ".", "_", "-", "+" and "/".
 */
public record PackagedTree(String source, String target) implements WireRecord {

    /** How it is read. */
    public static final Shape<PackagedTree> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String source = members_.required("source", Shapes.TEXT);
                        final String target = members_.required("target", Shapes.TEXT);
                        if (!members_.sound() || source == null || target == null) {
                            return null;
                        }
                        return new PackagedTree(source, target);
                    });

    /** Refuses a missing member and copies the lists. */
    public PackagedTree {
        Objects.requireNonNull(source, "source");
        Objects.requireNonNull(target, "target");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PackagedTree> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("source", this.source);
        document.put("target", this.target);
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
        return new Builder().source(this.source).target(this.target);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PackagedTree[source, target]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String source;
        private @Nullable String target;

        private Builder() {}

        /**
         * Sets source.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder source(final String value) {
            this.source = value;
            return this;
        }

        /**
         * Sets target.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder target(final String value) {
            this.target = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PackagedTree build() {
            return new PackagedTree(
                    Objects.requireNonNull(this.source, "source"),
                    Objects.requireNonNull(this.target, "target"));
        }
    }
}
