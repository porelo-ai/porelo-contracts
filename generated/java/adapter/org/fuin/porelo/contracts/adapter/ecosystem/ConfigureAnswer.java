package org.fuin.porelo.contracts.adapter.ecosystem;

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
 * The answer of Configure.
 *
 * @param files The member files.
 */
public record ConfigureAnswer(List<File> files) implements WireRecord {

    /** How it is read. */
    public static final Shape<ConfigureAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<File> files =
                                members_.required("files", Shapes.list(File.SHAPE));
                        if (!members_.sound() || files == null) {
                            return null;
                        }
                        return new ConfigureAnswer(files);
                    });

    /** Refuses a missing member and copies the lists. */
    public ConfigureAnswer {
        files = List.copyOf(files);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ConfigureAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("files", Shapes.each(this.files, each1 -> each1.toDocument()));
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
        return new Builder().files(this.files);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ConfigureAnswer[files]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<File> files;

        private Builder() {}

        /**
         * Sets files.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder files(final List<File> value) {
            this.files = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ConfigureAnswer build() {
            return new ConfigureAnswer(Objects.requireNonNull(this.files, "files"));
        }
    }
}
