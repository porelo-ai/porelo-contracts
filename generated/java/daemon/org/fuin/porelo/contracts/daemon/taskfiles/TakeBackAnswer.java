package org.fuin.porelo.contracts.daemon.taskfiles;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.fuin.porelo.contracts.daemon.common.HandedFile;
import org.jspecify.annotations.Nullable;

/**
 * The answer of TakeBack.
 *
 * @param file One file handed to a running task, as the record holds it.
 */
public record TakeBackAnswer(HandedFile file) implements WireRecord {

    /** How it is read. */
    public static final Shape<TakeBackAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final HandedFile file = members_.required("file", HandedFile.SHAPE);
                        if (!members_.sound() || file == null) {
                            return null;
                        }
                        return new TakeBackAnswer(file);
                    });

    /** Refuses a missing member and copies the lists. */
    public TakeBackAnswer {
        Objects.requireNonNull(file, "file");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<TakeBackAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("file", this.file.toDocument());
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
        return new Builder().file(this.file);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "TakeBackAnswer[file]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable HandedFile file;

        private Builder() {}

        /**
         * Sets file.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder file(final HandedFile value) {
            this.file = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public TakeBackAnswer build() {
            return new TakeBackAnswer(Objects.requireNonNull(this.file, "file"));
        }
    }
}
