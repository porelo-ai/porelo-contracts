package org.fuin.porelo.contracts.daemon.projects;

import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/** The request of NamedDefaultRepositories. */
public record NamedDefaultRepositoriesRequest() implements WireRecord {

    /** How it is read. */
    public static final Shape<NamedDefaultRepositoriesRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        if (!members_.sound()) {
                            return null;
                        }
                        return new NamedDefaultRepositoriesRequest();
                    });

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<NamedDefaultRepositoriesRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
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
        return new Builder();
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "NamedDefaultRepositoriesRequest[]";
    }

    /** Builds the record. */
    public static final class Builder {
        private Builder() {}

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public NamedDefaultRepositoriesRequest build() {
            return new NamedDefaultRepositoriesRequest();
        }
    }
}
