package org.fuin.porelo.contracts.daemon.taskcontrol;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The named error of this contract a start was refused with, as the call that started it was
 * answered.
 *
 * @param name The error's name, such as CallerKeyUsed.
 * @param parameters The error's parameters, as the error has them.
 */
public record StartRefusal(String name, Map<String, @Nullable Object> parameters)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<StartRefusal> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String name = members_.required("name", Shapes.TEXT);
                        final Map<String, @Nullable Object> parameters =
                                members_.required("parameters", Shapes.freeObject());
                        if (!members_.sound() || name == null || parameters == null) {
                            return null;
                        }
                        return new StartRefusal(name, parameters);
                    });

    /** Refuses a missing member and copies the lists. */
    public StartRefusal {
        Objects.requireNonNull(name, "name");
        parameters = Shapes.copy(parameters);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<StartRefusal> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("name", this.name);
        document.put("parameters", this.parameters);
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
        return new Builder().name(this.name).parameters(this.parameters);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "StartRefusal[name, parameters]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String name;
        private @Nullable Map<String, @Nullable Object> parameters;

        private Builder() {}

        /**
         * Sets name.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder name(final String value) {
            this.name = value;
            return this;
        }

        /**
         * Sets parameters.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder parameters(final Map<String, @Nullable Object> value) {
            this.parameters = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public StartRefusal build() {
            return new StartRefusal(
                    Objects.requireNonNull(this.name, "name"),
                    Objects.requireNonNull(this.parameters, "parameters"));
        }
    }
}
