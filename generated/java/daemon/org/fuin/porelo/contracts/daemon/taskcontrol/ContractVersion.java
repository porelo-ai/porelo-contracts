package org.fuin.porelo.contracts.daemon.taskcontrol;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * A contract the daemon serves.
 *
 * @param contract Its name, as the paths of its calls begin: TaskControl.
 * @param version Its version, MAJOR.MINOR.
 */
public record ContractVersion(String contract, String version) implements WireRecord {

    /** How it is read. */
    public static final Shape<ContractVersion> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String contract = members_.required("contract", Shapes.TEXT);
                        final String version = members_.required("version", Shapes.TEXT);
                        if (!members_.sound() || contract == null || version == null) {
                            return null;
                        }
                        return new ContractVersion(contract, version);
                    });

    /** Refuses a missing member and copies the lists. */
    public ContractVersion {
        Objects.requireNonNull(contract, "contract");
        Objects.requireNonNull(version, "version");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ContractVersion> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("contract", this.contract);
        document.put("version", this.version);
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
        return new Builder().contract(this.contract).version(this.version);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ContractVersion[contract, version]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String contract;
        private @Nullable String version;

        private Builder() {}

        /**
         * Sets contract.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder contract(final String value) {
            this.contract = value;
            return this;
        }

        /**
         * Sets version.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder version(final String value) {
            this.version = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ContractVersion build() {
            return new ContractVersion(
                    Objects.requireNonNull(this.contract, "contract"),
                    Objects.requireNonNull(this.version, "version"));
        }
    }
}
