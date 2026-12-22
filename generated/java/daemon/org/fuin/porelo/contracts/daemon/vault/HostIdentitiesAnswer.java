package org.fuin.porelo.contracts.daemon.vault;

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
 * The answer of HostIdentities.
 *
 * @param hosts The member hosts.
 */
public record HostIdentitiesAnswer(List<String> hosts) implements WireRecord {

    /** How it is read. */
    public static final Shape<HostIdentitiesAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<String> hosts =
                                members_.required("hosts", Shapes.list(Shapes.TEXT));
                        if (!members_.sound() || hosts == null) {
                            return null;
                        }
                        return new HostIdentitiesAnswer(hosts);
                    });

    /** Refuses a missing member and copies the lists. */
    public HostIdentitiesAnswer {
        hosts = List.copyOf(hosts);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<HostIdentitiesAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("hosts", this.hosts);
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
        return new Builder().hosts(this.hosts);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "HostIdentitiesAnswer[hosts]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<String> hosts;

        private Builder() {}

        /**
         * Sets hosts.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder hosts(final List<String> value) {
            this.hosts = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public HostIdentitiesAnswer build() {
            return new HostIdentitiesAnswer(Objects.requireNonNull(this.hosts, "hosts"));
        }
    }
}
