package org.fuin.porelo.contracts.daemon.common;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * Who granted an authorization, and when. Not a secret: the audit fact that a task acts as this
 * person.
 *
 * @param grantedBy The account that ran the grant.
 * @param grantedAt When, ISO 8601.
 */
public record Authorization(String grantedBy, String grantedAt) implements WireRecord {

    /** How it is read. */
    public static final Shape<Authorization> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String grantedBy = members_.required("grantedBy", Shapes.TEXT);
                        final String grantedAt = members_.required("grantedAt", Shapes.TEXT);
                        if (!members_.sound() || grantedBy == null || grantedAt == null) {
                            return null;
                        }
                        return new Authorization(grantedBy, grantedAt);
                    });

    /** Refuses a missing member and copies the lists. */
    public Authorization {
        Objects.requireNonNull(grantedBy, "grantedBy");
        Objects.requireNonNull(grantedAt, "grantedAt");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<Authorization> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("grantedBy", this.grantedBy);
        document.put("grantedAt", this.grantedAt);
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
        return new Builder().grantedBy(this.grantedBy).grantedAt(this.grantedAt);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "Authorization[grantedBy, grantedAt]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String grantedBy;
        private @Nullable String grantedAt;

        private Builder() {}

        /**
         * Sets grantedBy.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder grantedBy(final String value) {
            this.grantedBy = value;
            return this;
        }

        /**
         * Sets grantedAt.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder grantedAt(final String value) {
            this.grantedAt = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public Authorization build() {
            return new Authorization(
                    Objects.requireNonNull(this.grantedBy, "grantedBy"),
                    Objects.requireNonNull(this.grantedAt, "grantedAt"));
        }
    }
}
