package org.fuin.porelo.contracts.daemon.vault;

import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The request of Lock.
 *
 * @param vault When supplied, must resolve to this daemon's vault.
 */
public record LockRequest(@Nullable String vault) implements WireRecord {

    /** How it is read. */
    public static final Shape<LockRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String vault = members_.optional("vault", Shapes.TEXT);
                        if (!members_.sound()) {
                            return null;
                        }
                        return new LockRequest(vault);
                    });

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<LockRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        if (this.vault != null) {
            document.put("vault", this.vault);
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
        return new Builder().vault(this.vault);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "LockRequest[vault]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String vault;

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
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public LockRequest build() {
            return new LockRequest(this.vault);
        }
    }
}
