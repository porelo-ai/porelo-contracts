package org.fuin.porelo.contracts.daemon.vault;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.fuin.porelo.contracts.daemon.common.ClearedItem;
import org.fuin.porelo.contracts.daemon.common.MachineDeployKey;
import org.jspecify.annotations.Nullable;

/**
 * The answer of VaultClear.
 *
 * @param items Each thing, in the order it was handled.
 * @param keys The deploy keys this machine had at forges, for a person to remove there by title and
 *     fingerprint.
 * @param refused Whether it stopped before removing the vault: a running task holding a token, a
 *     locked vault, or a transport that could not clear a project's account.
 * @param kept Why it kept the vault, for a reader deciding on force: tasks (force does not get past
 *     it) or locked; "" when it did not.
 */
public record VaultClearAnswer(
        List<ClearedItem> items, List<MachineDeployKey> keys, boolean refused, String kept)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<VaultClearAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<ClearedItem> items =
                                members_.required("items", Shapes.list(ClearedItem.SHAPE));
                        final List<MachineDeployKey> keys =
                                members_.required("keys", Shapes.list(MachineDeployKey.SHAPE));
                        final Boolean refused = members_.required("refused", Shapes.TRUTH);
                        final String kept = members_.required("kept", Shapes.TEXT);
                        if (!members_.sound()
                                || items == null
                                || keys == null
                                || refused == null
                                || kept == null) {
                            return null;
                        }
                        return new VaultClearAnswer(items, keys, refused, kept);
                    });

    /** Refuses a missing member and copies the lists. */
    public VaultClearAnswer {
        items = List.copyOf(items);
        keys = List.copyOf(keys);
        Objects.requireNonNull(kept, "kept");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<VaultClearAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("items", Shapes.each(this.items, each1 -> each1.toDocument()));
        document.put("keys", Shapes.each(this.keys, each1 -> each1.toDocument()));
        document.put("refused", this.refused);
        document.put("kept", this.kept);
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
                .items(this.items)
                .keys(this.keys)
                .refused(this.refused)
                .kept(this.kept);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "VaultClearAnswer[items, keys, refused, kept]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<ClearedItem> items;
        private @Nullable List<MachineDeployKey> keys;
        private @Nullable Boolean refused;
        private @Nullable String kept;

        private Builder() {}

        /**
         * Sets items.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder items(final List<ClearedItem> value) {
            this.items = value;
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
         * Sets refused.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder refused(final boolean value) {
            this.refused = value;
            return this;
        }

        /**
         * Sets kept.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder kept(final String value) {
            this.kept = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public VaultClearAnswer build() {
            return new VaultClearAnswer(
                    Objects.requireNonNull(this.items, "items"),
                    Objects.requireNonNull(this.keys, "keys"),
                    Objects.requireNonNull(this.refused, "refused"),
                    Objects.requireNonNull(this.kept, "kept"));
        }
    }
}
