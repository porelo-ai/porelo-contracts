package org.fuin.porelo.contracts.messaging.transport;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * What `clear` prints.
 *
 * @param removed What it ended.
 * @param kept What stays, each with the reason.
 */
public record ClearAnswer(@Nullable List<String> removed, @Nullable List<Kept> kept)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<ClearAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<String> removed =
                                members_.optional("removed", Shapes.list(Shapes.TEXT));
                        final List<Kept> kept = members_.optional("kept", Shapes.list(Kept.SHAPE));
                        if (!members_.sound()) {
                            return null;
                        }
                        return new ClearAnswer(removed, kept);
                    });

    /** Refuses a missing member and copies the lists. */
    public ClearAnswer {
        removed = removed == null ? null : List.copyOf(removed);
        kept = kept == null ? null : List.copyOf(kept);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ClearAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        if (this.removed != null) {
            document.put("removed", this.removed);
        }
        if (this.kept != null) {
            document.put("kept", Shapes.each(this.kept, each1 -> each1.toDocument()));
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
        return new Builder().removed(this.removed).kept(this.kept);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ClearAnswer[removed, kept]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<String> removed;
        private @Nullable List<Kept> kept;

        private Builder() {}

        /**
         * Sets removed.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder removed(final @Nullable List<String> value) {
            this.removed = value;
            return this;
        }

        /**
         * Sets kept.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder kept(final @Nullable List<Kept> value) {
            this.kept = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ClearAnswer build() {
            return new ClearAnswer(this.removed, this.kept);
        }
    }
}
