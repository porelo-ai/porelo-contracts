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
 * The answer of HostVaultShare.
 *
 * @param open The member open.
 */
public record HostVaultShareAnswer(boolean open) implements WireRecord {

    /** How it is read. */
    public static final Shape<HostVaultShareAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Boolean open = members_.required("open", Shapes.TRUTH);
                        if (!members_.sound() || open == null) {
                            return null;
                        }
                        return new HostVaultShareAnswer(open);
                    });

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<HostVaultShareAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("open", this.open);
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
        return new Builder().open(this.open);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "HostVaultShareAnswer[open]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable Boolean open;

        private Builder() {}

        /**
         * Sets open.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder open(final boolean value) {
            this.open = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public HostVaultShareAnswer build() {
            return new HostVaultShareAnswer(Objects.requireNonNull(this.open, "open"));
        }
    }
}
