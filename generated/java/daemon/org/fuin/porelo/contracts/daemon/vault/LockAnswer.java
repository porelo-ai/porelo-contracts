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
 * The answer of Lock.
 *
 * @param keyring Whether the kernel keyring exists. A host share uses the daemon's locked memory
 *     instead.
 * @param wasCached Whether a cached way in was held and has now been dropped. False means it was
 *     already locked.
 * @param holding Running tasks whose credential proxy already read the credential and holds it in
 *     its own memory, where locking cannot reach. Stopping them is what ends that. An interface
 *     reporting "locked" without this would be claiming more than happened.
 */
public record LockAnswer(boolean keyring, boolean wasCached, long holding) implements WireRecord {

    /** How it is read. */
    public static final Shape<LockAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Boolean keyring = members_.required("keyring", Shapes.TRUTH);
                        final Boolean wasCached = members_.required("wasCached", Shapes.TRUTH);
                        final Long holding = members_.required("holding", Shapes.WHOLE);
                        if (!members_.sound()
                                || keyring == null
                                || wasCached == null
                                || holding == null) {
                            return null;
                        }
                        return new LockAnswer(keyring, wasCached, holding);
                    });

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<LockAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("keyring", this.keyring);
        document.put("wasCached", this.wasCached);
        document.put("holding", this.holding);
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
        return new Builder().keyring(this.keyring).wasCached(this.wasCached).holding(this.holding);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "LockAnswer[keyring, wasCached, holding]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable Boolean keyring;
        private @Nullable Boolean wasCached;
        private @Nullable Long holding;

        private Builder() {}

        /**
         * Sets keyring.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder keyring(final boolean value) {
            this.keyring = value;
            return this;
        }

        /**
         * Sets wasCached.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder wasCached(final boolean value) {
            this.wasCached = value;
            return this;
        }

        /**
         * Sets holding.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder holding(final long value) {
            this.holding = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public LockAnswer build() {
            return new LockAnswer(
                    Objects.requireNonNull(this.keyring, "keyring"),
                    Objects.requireNonNull(this.wasCached, "wasCached"),
                    Objects.requireNonNull(this.holding, "holding"));
        }
    }
}
