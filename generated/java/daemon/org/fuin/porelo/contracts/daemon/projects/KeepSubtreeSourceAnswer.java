package org.fuin.porelo.contracts.daemon.projects;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.fuin.porelo.contracts.daemon.common.Subtree;
import org.jspecify.annotations.Nullable;

/**
 * The answer of KeepSubtreeSource.
 *
 * @param subtree A subtree of a checkout, as its history and this machine say.
 */
public record KeepSubtreeSourceAnswer(Subtree subtree) implements WireRecord {

    /** How it is read. */
    public static final Shape<KeepSubtreeSourceAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Subtree subtree = members_.required("subtree", Subtree.SHAPE);
                        if (!members_.sound() || subtree == null) {
                            return null;
                        }
                        return new KeepSubtreeSourceAnswer(subtree);
                    });

    /** Refuses a missing member and copies the lists. */
    public KeepSubtreeSourceAnswer {
        Objects.requireNonNull(subtree, "subtree");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<KeepSubtreeSourceAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("subtree", this.subtree.toDocument());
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
        return new Builder().subtree(this.subtree);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "KeepSubtreeSourceAnswer[subtree]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable Subtree subtree;

        private Builder() {}

        /**
         * Sets subtree.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder subtree(final Subtree value) {
            this.subtree = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public KeepSubtreeSourceAnswer build() {
            return new KeepSubtreeSourceAnswer(Objects.requireNonNull(this.subtree, "subtree"));
        }
    }
}
