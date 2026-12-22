package org.fuin.porelo.contracts.daemon.projects;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.fuin.porelo.contracts.daemon.common.MachineDeployKey;
import org.jspecify.annotations.Nullable;

/**
 * The answer of RemoveFromDefault.
 *
 * @param removed The member removed.
 * @param keys The member keys.
 */
public record RemoveFromDefaultAnswer(boolean removed, List<MachineDeployKey> keys)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<RemoveFromDefaultAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Boolean removed = members_.required("removed", Shapes.TRUTH);
                        final List<MachineDeployKey> keys =
                                members_.required("keys", Shapes.list(MachineDeployKey.SHAPE));
                        if (!members_.sound() || removed == null || keys == null) {
                            return null;
                        }
                        return new RemoveFromDefaultAnswer(removed, keys);
                    });

    /** Refuses a missing member and copies the lists. */
    public RemoveFromDefaultAnswer {
        keys = List.copyOf(keys);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<RemoveFromDefaultAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("removed", this.removed);
        document.put("keys", Shapes.each(this.keys, each1 -> each1.toDocument()));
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
        return new Builder().removed(this.removed).keys(this.keys);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "RemoveFromDefaultAnswer[removed, keys]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable Boolean removed;
        private @Nullable List<MachineDeployKey> keys;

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
         * Sets keys.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder keys(final List<MachineDeployKey> value) {
            this.keys = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public RemoveFromDefaultAnswer build() {
            return new RemoveFromDefaultAnswer(
                    Objects.requireNonNull(this.removed, "removed"),
                    Objects.requireNonNull(this.keys, "keys"));
        }
    }
}
