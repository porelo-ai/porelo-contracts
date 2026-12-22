package org.fuin.porelo.contracts.adapter.agent;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The answer of Definition.
 *
 * @param definition Everything about an agent that is data rather than behavior. A member that is
 *     absent declares nothing.
 */
public record DefinitionAnswer(Definition definition) implements WireRecord {

    /** How it is read. */
    public static final Shape<DefinitionAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Definition definition =
                                members_.required("definition", Definition.SHAPE);
                        if (!members_.sound() || definition == null) {
                            return null;
                        }
                        return new DefinitionAnswer(definition);
                    });

    /** Refuses a missing member and copies the lists. */
    public DefinitionAnswer {
        Objects.requireNonNull(definition, "definition");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<DefinitionAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("definition", this.definition.toDocument());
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
        return new Builder().definition(this.definition);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "DefinitionAnswer[definition]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable Definition definition;

        private Builder() {}

        /**
         * Sets definition.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder definition(final Definition value) {
            this.definition = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public DefinitionAnswer build() {
            return new DefinitionAnswer(Objects.requireNonNull(this.definition, "definition"));
        }
    }
}
