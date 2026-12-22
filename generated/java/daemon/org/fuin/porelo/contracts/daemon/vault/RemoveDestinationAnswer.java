package org.fuin.porelo.contracts.daemon.vault;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The answer of RemoveDestination.
 *
 * @param removed The member removed.
 * @param file The member file.
 */
public record RemoveDestinationAnswer(boolean removed, String file) implements WireRecord {

    /** How it is read. */
    public static final Shape<RemoveDestinationAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Boolean removed = members_.required("removed", Shapes.TRUTH);
                        final String file = members_.required("file", Shapes.TEXT);
                        if (!members_.sound() || removed == null || file == null) {
                            return null;
                        }
                        return new RemoveDestinationAnswer(removed, file);
                    });

    /** Refuses a missing member and copies the lists. */
    public RemoveDestinationAnswer {
        Objects.requireNonNull(file, "file");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<RemoveDestinationAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("removed", this.removed);
        document.put("file", this.file);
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
        return new Builder().removed(this.removed).file(this.file);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "RemoveDestinationAnswer[removed, file]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable Boolean removed;
        private @Nullable String file;

        private Builder() {}

        /**
         * Sets removed.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder removed(final boolean value) {
            this.removed = value;
            return this;
        }

        /**
         * Sets file.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder file(final String value) {
            this.file = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public RemoveDestinationAnswer build() {
            return new RemoveDestinationAnswer(
                    Objects.requireNonNull(this.removed, "removed"),
                    Objects.requireNonNull(this.file, "file"));
        }
    }
}
