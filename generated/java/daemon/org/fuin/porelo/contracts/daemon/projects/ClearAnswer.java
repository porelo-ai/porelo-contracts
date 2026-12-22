package org.fuin.porelo.contracts.daemon.projects;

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
 * The answer of Clear.
 *
 * @param items Each thing, in the order it was handled.
 * @param keys The deploy keys this machine had at forges, for a person to remove there by title and
 *     fingerprint.
 * @param signer This machine's machine-signers line, for a person to take out of each project that
 *     lists it; "" when it has no message key.
 * @param refused Whether it stopped before removing anything: work nobody reviewed, or a running
 *     task. force clears it.
 */
public record ClearAnswer(
        List<ClearedItem> items, List<MachineDeployKey> keys, String signer, boolean refused)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<ClearAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<ClearedItem> items =
                                members_.required("items", Shapes.list(ClearedItem.SHAPE));
                        final List<MachineDeployKey> keys =
                                members_.required("keys", Shapes.list(MachineDeployKey.SHAPE));
                        final String signer = members_.required("signer", Shapes.TEXT);
                        final Boolean refused = members_.required("refused", Shapes.TRUTH);
                        if (!members_.sound()
                                || items == null
                                || keys == null
                                || signer == null
                                || refused == null) {
                            return null;
                        }
                        return new ClearAnswer(items, keys, signer, refused);
                    });

    /** Refuses a missing member and copies the lists. */
    public ClearAnswer {
        items = List.copyOf(items);
        keys = List.copyOf(keys);
        Objects.requireNonNull(signer, "signer");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ClearAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("items", Shapes.each(this.items, each1 -> each1.toDocument()));
        document.put("keys", Shapes.each(this.keys, each1 -> each1.toDocument()));
        document.put("signer", this.signer);
        document.put("refused", this.refused);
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
                .signer(this.signer)
                .refused(this.refused);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ClearAnswer[items, keys, signer, refused]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<ClearedItem> items;
        private @Nullable List<MachineDeployKey> keys;
        private @Nullable String signer;
        private @Nullable Boolean refused;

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
         * Sets signer.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder signer(final String value) {
            this.signer = value;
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
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ClearAnswer build() {
            return new ClearAnswer(
                    Objects.requireNonNull(this.items, "items"),
                    Objects.requireNonNull(this.keys, "keys"),
                    Objects.requireNonNull(this.signer, "signer"),
                    Objects.requireNonNull(this.refused, "refused"));
        }
    }
}
