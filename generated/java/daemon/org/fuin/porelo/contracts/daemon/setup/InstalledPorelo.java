package org.fuin.porelo.contracts.daemon.setup;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The Porelo installed on the machine.
 *
 * @param version The version of its package.
 */
public record InstalledPorelo(String version) implements WireRecord {

    /** How it is read. */
    public static final Shape<InstalledPorelo> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String version = members_.required("version", Shapes.TEXT);
                        if (!members_.sound() || version == null) {
                            return null;
                        }
                        return new InstalledPorelo(version);
                    });

    /** Refuses a missing member and copies the lists. */
    public InstalledPorelo {
        Objects.requireNonNull(version, "version");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<InstalledPorelo> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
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
        return new Builder().version(this.version);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "InstalledPorelo[version]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String version;

        private Builder() {}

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
        public InstalledPorelo build() {
            return new InstalledPorelo(Objects.requireNonNull(this.version, "version"));
        }
    }
}
