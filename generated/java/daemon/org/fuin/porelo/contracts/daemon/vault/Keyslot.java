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
 * One way to open the vault.
 *
 * @param id Assigned by the node and kept by the device beside its share. Not derived from the
 *     share: the node discards that at enrollment and could derive nothing from it later.
 * @param name What a person called this device. Shown in a list; never an identifier.
 * @param storage USER_SCOPED, APPLICATION_SCOPED, FIDO2 or TPM2, as the device declared it.
 *     Recorded, not verified - this machine cannot check what another one does with its own
 *     keystore.
 * @param enrolled The member enrolled.
 * @param lastUsed "" when it has not been used since it was enrolled.
 * @param self True only for the slot whose share this machine is currently holding, so a list can
 *     mark "this device". About the session, not about the file.
 * @param recovery True for the passphrase, which is keyslot 0, is recovery only, and is not a
 *     device.
 */
public record Keyslot(
        String id,
        String name,
        String storage,
        String enrolled,
        String lastUsed,
        boolean self,
        boolean recovery)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<Keyslot> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String id = members_.required("id", Shapes.TEXT);
                        final String name = members_.required("name", Shapes.TEXT);
                        final String storage = members_.required("storage", Shapes.TEXT);
                        final String enrolled = members_.required("enrolled", Shapes.TEXT);
                        final String lastUsed = members_.required("lastUsed", Shapes.TEXT);
                        final Boolean self = members_.required("self", Shapes.TRUTH);
                        final Boolean recovery = members_.required("recovery", Shapes.TRUTH);
                        if (!members_.sound()
                                || id == null
                                || name == null
                                || storage == null
                                || enrolled == null
                                || lastUsed == null
                                || self == null
                                || recovery == null) {
                            return null;
                        }
                        return new Keyslot(id, name, storage, enrolled, lastUsed, self, recovery);
                    });

    /** Refuses a missing member and copies the lists. */
    public Keyslot {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(storage, "storage");
        Objects.requireNonNull(enrolled, "enrolled");
        Objects.requireNonNull(lastUsed, "lastUsed");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<Keyslot> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("id", this.id);
        document.put("name", this.name);
        document.put("storage", this.storage);
        document.put("enrolled", this.enrolled);
        document.put("lastUsed", this.lastUsed);
        document.put("self", this.self);
        document.put("recovery", this.recovery);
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
        return new Builder()
                .id(this.id)
                .name(this.name)
                .storage(this.storage)
                .enrolled(this.enrolled)
                .lastUsed(this.lastUsed)
                .self(this.self)
                .recovery(this.recovery);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "Keyslot[id, name, storage, enrolled, lastUsed, self, recovery]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String id;
        private @Nullable String name;
        private @Nullable String storage;
        private @Nullable String enrolled;
        private @Nullable String lastUsed;
        private @Nullable Boolean self;
        private @Nullable Boolean recovery;

        private Builder() {}

        /**
         * Sets id.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder id(final String value) {
            this.id = value;
            return this;
        }

        /**
         * Sets name.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder name(final String value) {
            this.name = value;
            return this;
        }

        /**
         * Sets storage.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder storage(final String value) {
            this.storage = value;
            return this;
        }

        /**
         * Sets enrolled.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder enrolled(final String value) {
            this.enrolled = value;
            return this;
        }

        /**
         * Sets lastUsed.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder lastUsed(final String value) {
            this.lastUsed = value;
            return this;
        }

        /**
         * Sets self.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder self(final boolean value) {
            this.self = value;
            return this;
        }

        /**
         * Sets recovery.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder recovery(final boolean value) {
            this.recovery = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public Keyslot build() {
            return new Keyslot(
                    Objects.requireNonNull(this.id, "id"),
                    Objects.requireNonNull(this.name, "name"),
                    Objects.requireNonNull(this.storage, "storage"),
                    Objects.requireNonNull(this.enrolled, "enrolled"),
                    Objects.requireNonNull(this.lastUsed, "lastUsed"),
                    Objects.requireNonNull(this.self, "self"),
                    Objects.requireNonNull(this.recovery, "recovery"));
        }
    }
}
