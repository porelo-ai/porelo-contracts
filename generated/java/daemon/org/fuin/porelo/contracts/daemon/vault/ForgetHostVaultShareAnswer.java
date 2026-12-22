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
 * The answer of ForgetHostVaultShare.
 *
 * @param wasHeld The member wasHeld.
 */
public record ForgetHostVaultShareAnswer(boolean wasHeld) implements WireRecord {

    /** How it is read. */
    public static final Shape<ForgetHostVaultShareAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Boolean wasHeld = members_.required("wasHeld", Shapes.TRUTH);
                        if (!members_.sound() || wasHeld == null) {
                            return null;
                        }
                        return new ForgetHostVaultShareAnswer(wasHeld);
                    });

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ForgetHostVaultShareAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("wasHeld", this.wasHeld);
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
        return new Builder().wasHeld(this.wasHeld);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ForgetHostVaultShareAnswer[wasHeld]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable Boolean wasHeld;

        private Builder() {}

        /**
         * Sets wasHeld.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder wasHeld(final boolean value) {
            this.wasHeld = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ForgetHostVaultShareAnswer build() {
            return new ForgetHostVaultShareAnswer(Objects.requireNonNull(this.wasHeld, "wasHeld"));
        }
    }
}
