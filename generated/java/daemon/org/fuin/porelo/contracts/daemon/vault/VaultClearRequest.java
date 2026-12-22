package org.fuin.porelo.contracts.daemon.vault;

import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The request of VaultClear.
 *
 * @param vault When supplied, must resolve to this daemon's vault.
 * @param dryRun Says what would go, and removes nothing.
 * @param force Clears a locked vault unread, or one whose transport could not clear a project's
 *     account.
 */
public record VaultClearRequest(
        @Nullable String vault, @Nullable Boolean dryRun, @Nullable Boolean force)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<VaultClearRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String vault = members_.optional("vault", Shapes.TEXT);
                        final Boolean dryRun = members_.optional("dryRun", Shapes.TRUTH);
                        final Boolean force = members_.optional("force", Shapes.TRUTH);
                        if (!members_.sound()) {
                            return null;
                        }
                        return new VaultClearRequest(vault, dryRun, force);
                    });

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<VaultClearRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        if (this.vault != null) {
            document.put("vault", this.vault);
        }
        if (this.dryRun != null) {
            document.put("dryRun", this.dryRun);
        }
        if (this.force != null) {
            document.put("force", this.force);
        }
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
        return new Builder().vault(this.vault).dryRun(this.dryRun).force(this.force);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "VaultClearRequest[vault, dryRun, force]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String vault;
        private @Nullable Boolean dryRun;
        private @Nullable Boolean force;

        private Builder() {}

        /**
         * Sets vault.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder vault(final @Nullable String value) {
            this.vault = value;
            return this;
        }

        /**
         * Sets dryRun.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder dryRun(final @Nullable Boolean value) {
            this.dryRun = value;
            return this;
        }

        /**
         * Sets force.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder force(final @Nullable Boolean value) {
            this.force = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public VaultClearRequest build() {
            return new VaultClearRequest(this.vault, this.dryRun, this.force);
        }
    }
}
