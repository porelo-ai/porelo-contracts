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
 * The answer of CredentialReplace.
 *
 * @param changed Whether the vault was written; false when the entry already held exactly this.
 */
public record CredentialReplaceAnswer(boolean changed) implements WireRecord {

    /** How it is read. */
    public static final Shape<CredentialReplaceAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Boolean changed = members_.required("changed", Shapes.TRUTH);
                        if (!members_.sound() || changed == null) {
                            return null;
                        }
                        return new CredentialReplaceAnswer(changed);
                    });

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<CredentialReplaceAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("changed", this.changed);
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
        return new Builder().changed(this.changed);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "CredentialReplaceAnswer[changed]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable Boolean changed;

        private Builder() {}

        /**
         * Sets changed.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder changed(final boolean value) {
            this.changed = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public CredentialReplaceAnswer build() {
            return new CredentialReplaceAnswer(Objects.requireNonNull(this.changed, "changed"));
        }
    }
}
