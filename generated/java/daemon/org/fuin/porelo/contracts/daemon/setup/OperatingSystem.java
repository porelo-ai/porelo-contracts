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
 * The operating system, from /etc/os-release.
 *
 * @param id Its ID, such as "debian".
 * @param version Its VERSION_ID, such as "13"; absent where the system names none.
 * @param name Its PRETTY_NAME, for a person.
 * @param processor The processor's architecture as `uname -m` says it, such as "x86_64".
 */
public record OperatingSystem(String id, @Nullable String version, String name, String processor)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<OperatingSystem> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String id = members_.required("id", Shapes.TEXT);
                        final String version = members_.optional("version", Shapes.TEXT);
                        final String name = members_.required("name", Shapes.TEXT);
                        final String processor = members_.required("processor", Shapes.TEXT);
                        if (!members_.sound() || id == null || name == null || processor == null) {
                            return null;
                        }
                        return new OperatingSystem(id, version, name, processor);
                    });

    /** Refuses a missing member and copies the lists. */
    public OperatingSystem {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(processor, "processor");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<OperatingSystem> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("id", this.id);
        if (this.version != null) {
            document.put("version", this.version);
        }
        document.put("name", this.name);
        document.put("processor", this.processor);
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
                .version(this.version)
                .name(this.name)
                .processor(this.processor);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "OperatingSystem[id, version, name, processor]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String id;
        private @Nullable String version;
        private @Nullable String name;
        private @Nullable String processor;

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
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder version(final @Nullable String value) {
            this.version = value;
            return this;
        }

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
         * Sets processor.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder processor(final String value) {
            this.processor = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public OperatingSystem build() {
            return new OperatingSystem(
                    Objects.requireNonNull(this.id, "id"),
                    this.version,
                    Objects.requireNonNull(this.name, "name"),
                    Objects.requireNonNull(this.processor, "processor"));
        }
    }
}
