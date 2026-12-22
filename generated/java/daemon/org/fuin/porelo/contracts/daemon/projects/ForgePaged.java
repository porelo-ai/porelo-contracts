package org.fuin.porelo.contracts.daemon.projects;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * How much of an answer there is when its reply holds only the first rows.
 *
 * @param reading What the Page call takes: these rows, a search already applied. Not the answer's
 *     own reading.
 * @param total The member total.
 * @param next Where the next page starts, as the Page call's from.
 */
public record ForgePaged(String reading, long total, long next) implements WireRecord {

    /** How it is read. */
    public static final Shape<ForgePaged> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String reading = members_.required("reading", Shapes.TEXT);
                        final Long total = members_.required("total", Shapes.WHOLE);
                        final Long next = members_.required("next", Shapes.WHOLE);
                        if (!members_.sound() || reading == null || total == null || next == null) {
                            return null;
                        }
                        return new ForgePaged(reading, total, next);
                    });

    /** Refuses a missing member and copies the lists. */
    public ForgePaged {
        Objects.requireNonNull(reading, "reading");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ForgePaged> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("reading", this.reading);
        document.put("total", this.total);
        document.put("next", this.next);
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
        return new Builder().reading(this.reading).total(this.total).next(this.next);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ForgePaged[reading, total, next]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String reading;
        private @Nullable Long total;
        private @Nullable Long next;

        private Builder() {}

        /**
         * Sets reading.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder reading(final String value) {
            this.reading = value;
            return this;
        }

        /**
         * Sets total.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder total(final long value) {
            this.total = value;
            return this;
        }

        /**
         * Sets next.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder next(final long value) {
            this.next = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ForgePaged build() {
            return new ForgePaged(
                    Objects.requireNonNull(this.reading, "reading"),
                    Objects.requireNonNull(this.total, "total"),
                    Objects.requireNonNull(this.next, "next"));
        }
    }
}
