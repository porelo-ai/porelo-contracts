package org.fuin.porelo.contracts.adapter.admin;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The answer of AddDeployKey.
 *
 * @param id The member id.
 * @param added The member added.
 */
public record AddDeployKeyAnswer(String id, boolean added) implements WireRecord {

    /** How it is read. */
    public static final Shape<AddDeployKeyAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String id = members_.required("id", Shapes.TEXT);
                        final Boolean added = members_.required("added", Shapes.TRUTH);
                        if (!members_.sound() || id == null || added == null) {
                            return null;
                        }
                        return new AddDeployKeyAnswer(id, added);
                    });

    /** Refuses a missing member and copies the lists. */
    public AddDeployKeyAnswer {
        Objects.requireNonNull(id, "id");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<AddDeployKeyAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("id", this.id);
        document.put("added", this.added);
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
        return new Builder().id(this.id).added(this.added);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "AddDeployKeyAnswer[id, added]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String id;
        private @Nullable Boolean added;

        private Builder() {}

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
         * Sets added.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder added(final boolean value) {
            this.added = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public AddDeployKeyAnswer build() {
            return new AddDeployKeyAnswer(
                    Objects.requireNonNull(this.id, "id"),
                    Objects.requireNonNull(this.added, "added"));
        }
    }
}
