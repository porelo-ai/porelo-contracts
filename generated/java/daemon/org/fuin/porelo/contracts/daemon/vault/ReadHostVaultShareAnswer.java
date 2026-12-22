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
 * The answer of ReadHostVaultShare.
 *
 * @param share The member share.
 */
public record ReadHostVaultShareAnswer(String share) implements WireRecord {

    /** How it is read. */
    public static final Shape<ReadHostVaultShareAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String share = members_.required("share", Shapes.TEXT);
                        if (!members_.sound() || share == null) {
                            return null;
                        }
                        return new ReadHostVaultShareAnswer(share);
                    });

    /** Refuses a missing member and copies the lists. */
    public ReadHostVaultShareAnswer {
        Objects.requireNonNull(share, "share");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ReadHostVaultShareAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("share", this.share);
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
        return new Builder().share(this.share);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ReadHostVaultShareAnswer[share]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String share;

        private Builder() {}

        /**
         * Sets share.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder share(final String value) {
            this.share = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ReadHostVaultShareAnswer build() {
            return new ReadHostVaultShareAnswer(Objects.requireNonNull(this.share, "share"));
        }
    }
}
