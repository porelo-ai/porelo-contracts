package org.fuin.porelo.contracts.adapter.common;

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
 * The address forms under which the adapter's instances host git, each with scheme, host and port
 * and ending in "/", as "https://forge.example/" and "ssh://git&#64;forge.example/"; "&lt;host&gt;"
 * stands for any instance's host.
 *
 * @param addresses The member addresses.
 */
public record Git(List<String> addresses) implements WireRecord {

    /** How it is read. */
    public static final Shape<Git> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<String> addresses =
                                members_.required("addresses", Shapes.list(Shapes.TEXT));
                        if (!members_.sound() || addresses == null) {
                            return null;
                        }
                        return new Git(addresses);
                    });

    /** Refuses a missing member and copies the lists. */
    public Git {
        addresses = List.copyOf(addresses);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<Git> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("addresses", this.addresses);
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
        return new Builder().addresses(this.addresses);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "Git[addresses]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<String> addresses;

        private Builder() {}

        /**
         * Sets addresses.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder addresses(final List<String> value) {
            this.addresses = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public Git build() {
            return new Git(Objects.requireNonNull(this.addresses, "addresses"));
        }
    }
}
