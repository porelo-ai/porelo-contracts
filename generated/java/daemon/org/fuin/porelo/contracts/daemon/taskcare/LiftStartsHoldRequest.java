package org.fuin.porelo.contracts.daemon.taskcare;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The request of LiftStartsHold.
 *
 * @param kind The member kind.
 * @param id The member id.
 */
public record LiftStartsHoldRequest(String kind, String id) implements WireRecord {

    /** How it is read. */
    public static final Shape<LiftStartsHoldRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String kind = members_.required("kind", Shapes.TEXT);
                        final String id = members_.required("id", Shapes.TEXT);
                        if (!members_.sound() || kind == null || id == null) {
                            return null;
                        }
                        return new LiftStartsHoldRequest(kind, id);
                    });

    /** Refuses a missing member and copies the lists. */
    public LiftStartsHoldRequest {
        Objects.requireNonNull(kind, "kind");
        Objects.requireNonNull(id, "id");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<LiftStartsHoldRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("kind", this.kind);
        document.put("id", this.id);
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
        return new Builder().kind(this.kind).id(this.id);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "LiftStartsHoldRequest[kind, id]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String kind;
        private @Nullable String id;

        private Builder() {}

        /**
         * Sets kind.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder kind(final String value) {
            this.kind = value;
            return this;
        }

        /**
         * Sets id.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder id(final String value) {
            this.id = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public LiftStartsHoldRequest build() {
            return new LiftStartsHoldRequest(
                    Objects.requireNonNull(this.kind, "kind"),
                    Objects.requireNonNull(this.id, "id"));
        }
    }
}
