package org.fuin.porelo.contracts.planner;

import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * An issue an issue of the board waits on that the board does not hold.
 *
 * @param reference The issue's id as the tracker names it, which for one outside the project may
 *     hold a `/`, such as `other-org/elsewhere#7`; or null when the tracker names a blocker the
 *     person's login cannot read.
 * @param done Whether it is done; null when it could not be read, which holds the issue back as not
 *     done.
 * @param link Where a person reads it on the tracker, or null when not known.
 */
public record Wait(@Nullable String reference, @Nullable Boolean done, @Nullable String link)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<Wait> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String reference = members_.nullable("reference", Shapes.TEXT);
                        final Boolean done = members_.nullable("done", Shapes.TRUTH);
                        final String link = members_.nullable("link", Shapes.TEXT);
                        if (!members_.sound()) {
                            return null;
                        }
                        return new Wait(reference, done, link);
                    });

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<Wait> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("reference", this.reference);
        document.put("done", this.done);
        document.put("link", this.link);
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
        return new Builder().reference(this.reference).done(this.done).link(this.link);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "Wait[reference, done, link]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String reference;
        private @Nullable Boolean done;
        private @Nullable String link;

        private Builder() {}

        /**
         * Sets reference.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder reference(final @Nullable String value) {
            this.reference = value;
            return this;
        }

        /**
         * Sets done.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder done(final @Nullable Boolean value) {
            this.done = value;
            return this;
        }

        /**
         * Sets link.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder link(final @Nullable String value) {
            this.link = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public Wait build() {
            return new Wait(this.reference, this.done, this.link);
        }
    }
}
