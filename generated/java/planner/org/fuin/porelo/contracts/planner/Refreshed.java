package org.fuin.porelo.contracts.planner;

import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The revision after a fetch.
 *
 * @param revision The revision, or null for a tracked project that holds no board yet.
 */
public record Refreshed(@Nullable String revision) implements WireRecord {

    /** How it is read. */
    public static final Shape<Refreshed> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String revision = members_.nullable("revision", Shapes.TEXT);
                        if (!members_.sound()) {
                            return null;
                        }
                        return new Refreshed(revision);
                    });

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<Refreshed> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("revision", this.revision);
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
        return new Builder().revision(this.revision);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "Refreshed[revision]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String revision;

        private Builder() {}

        /**
         * Sets revision.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder revision(final @Nullable String value) {
            this.revision = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public Refreshed build() {
            return new Refreshed(this.revision);
        }
    }
}
