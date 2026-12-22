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
 * The request of LeaveDefault.
 *
 * @param name The repository's name in 'default', as NamedDefaultRepositories gives it.
 */
public record LeaveDefaultRequest(String name) implements WireRecord {

    /** How it is read. */
    public static final Shape<LeaveDefaultRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String name = members_.required("name", Shapes.TEXT);
                        if (!members_.sound() || name == null) {
                            return null;
                        }
                        return new LeaveDefaultRequest(name);
                    });

    /** Refuses a missing member and copies the lists. */
    public LeaveDefaultRequest {
        Objects.requireNonNull(name, "name");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<LeaveDefaultRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("name", this.name);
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
        return new Builder().name(this.name);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "LeaveDefaultRequest[name]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String name;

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
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public LeaveDefaultRequest build() {
            return new LeaveDefaultRequest(Objects.requireNonNull(this.name, "name"));
        }
    }
}
