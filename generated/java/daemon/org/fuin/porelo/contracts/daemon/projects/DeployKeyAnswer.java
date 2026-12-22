package org.fuin.porelo.contracts.daemon.projects;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.fuin.porelo.contracts.daemon.common.MachineDeployKey;
import org.jspecify.annotations.Nullable;

/**
 * The answer of DeployKey.
 *
 * @param key A deploy key this machine made for one repository: the public half, for a person or an
 *     interface to register at the forge. The secret half never leaves this machine's vault.
 */
public record DeployKeyAnswer(MachineDeployKey key) implements WireRecord {

    /** How it is read. */
    public static final Shape<DeployKeyAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final MachineDeployKey key =
                                members_.required("key", MachineDeployKey.SHAPE);
                        if (!members_.sound() || key == null) {
                            return null;
                        }
                        return new DeployKeyAnswer(key);
                    });

    /** Refuses a missing member and copies the lists. */
    public DeployKeyAnswer {
        Objects.requireNonNull(key, "key");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<DeployKeyAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("key", this.key.toDocument());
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
        return new Builder().key(this.key);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "DeployKeyAnswer[key]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable MachineDeployKey key;

        private Builder() {}

        /**
         * Sets key.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder key(final MachineDeployKey value) {
            this.key = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public DeployKeyAnswer build() {
            return new DeployKeyAnswer(Objects.requireNonNull(this.key, "key"));
        }
    }
}
