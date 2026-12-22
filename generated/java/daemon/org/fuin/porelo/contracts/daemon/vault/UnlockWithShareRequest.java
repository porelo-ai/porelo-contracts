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
 * The request of UnlockWithShare.
 *
 * @param vault When supplied, must resolve to this daemon's vault.
 * @param share The opening share, base64.
 * @param minutes Device shares only: how long, in minutes. Absent means eight hours; omit for a
 *     host share.
 */
public record UnlockWithShareRequest(@Nullable String vault, String share, @Nullable Long minutes)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<UnlockWithShareRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String vault = members_.optional("vault", Shapes.TEXT);
                        final String share = members_.required("share", Shapes.TEXT);
                        final Long minutes = members_.optional("minutes", Shapes.WHOLE);
                        if (!members_.sound() || share == null) {
                            return null;
                        }
                        return new UnlockWithShareRequest(vault, share, minutes);
                    });

    /** Refuses a missing member and copies the lists. */
    public UnlockWithShareRequest {
        Objects.requireNonNull(share, "share");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<UnlockWithShareRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        if (this.vault != null) {
            document.put("vault", this.vault);
        }
        document.put("share", this.share);
        if (this.minutes != null) {
            document.put("minutes", this.minutes);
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
        return new Builder().vault(this.vault).share(this.share).minutes(this.minutes);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "UnlockWithShareRequest[vault, share, minutes]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String vault;
        private @Nullable String share;
        private @Nullable Long minutes;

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
         * Sets minutes.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder minutes(final @Nullable Long value) {
            this.minutes = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public UnlockWithShareRequest build() {
            return new UnlockWithShareRequest(
                    this.vault, Objects.requireNonNull(this.share, "share"), this.minutes);
        }
    }
}
