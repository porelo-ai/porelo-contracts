package org.fuin.porelo.contracts.adapter.ecosystem;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The answer of OfferedCredentials.
 *
 * @param offers The member offers.
 * @param notOffered The member notOffered.
 */
public record OfferedCredentialsAnswer(List<Offer> offers, List<NotOffered> notOffered)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<OfferedCredentialsAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<Offer> offers =
                                members_.required("offers", Shapes.list(Offer.SHAPE));
                        final List<NotOffered> notOffered =
                                members_.required("notOffered", Shapes.list(NotOffered.SHAPE));
                        if (!members_.sound() || offers == null || notOffered == null) {
                            return null;
                        }
                        return new OfferedCredentialsAnswer(offers, notOffered);
                    });

    /** Refuses a missing member and copies the lists. */
    public OfferedCredentialsAnswer {
        offers = List.copyOf(offers);
        notOffered = List.copyOf(notOffered);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<OfferedCredentialsAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("offers", Shapes.each(this.offers, each1 -> each1.toDocument()));
        document.put("notOffered", Shapes.each(this.notOffered, each1 -> each1.toDocument()));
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
        return new Builder().offers(this.offers).notOffered(this.notOffered);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "OfferedCredentialsAnswer[offers, notOffered]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<Offer> offers;
        private @Nullable List<NotOffered> notOffered;

        private Builder() {}

        /**
         * Sets offers.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder offers(final List<Offer> value) {
            this.offers = value;
            return this;
        }

        /**
         * Sets notOffered.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder notOffered(final List<NotOffered> value) {
            this.notOffered = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public OfferedCredentialsAnswer build() {
            return new OfferedCredentialsAnswer(
                    Objects.requireNonNull(this.offers, "offers"),
                    Objects.requireNonNull(this.notOffered, "notOffered"));
        }
    }
}
