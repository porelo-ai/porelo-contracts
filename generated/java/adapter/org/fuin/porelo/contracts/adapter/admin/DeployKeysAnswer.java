package org.fuin.porelo.contracts.adapter.admin;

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
 * The answer of DeployKeys.
 *
 * @param keys The member keys.
 */
public record DeployKeysAnswer(List<DeployKey> keys) implements WireRecord {

    /** How it is read. */
    public static final Shape<DeployKeysAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<DeployKey> keys =
                                members_.required("keys", Shapes.list(DeployKey.SHAPE));
                        if (!members_.sound() || keys == null) {
                            return null;
                        }
                        return new DeployKeysAnswer(keys);
                    });

    /** Refuses a missing member and copies the lists. */
    public DeployKeysAnswer {
        keys = List.copyOf(keys);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<DeployKeysAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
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
        return new Builder().keys(this.keys);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "DeployKeysAnswer[keys]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<DeployKey> keys;

        private Builder() {}

        /**
         * Sets keys.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder keys(final List<DeployKey> value) {
            this.keys = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public DeployKeysAnswer build() {
            return new DeployKeysAnswer(Objects.requireNonNull(this.keys, "keys"));
        }
    }
}
