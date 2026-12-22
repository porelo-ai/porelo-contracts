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
 * The request of Find.
 *
 * @param configDirectory The member configDirectory.
 */
public record FindRequest(String configDirectory) implements WireRecord {

    /** How it is read. */
    public static final Shape<FindRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String configDirectory =
                                members_.required("configDirectory", Shapes.TEXT);
                        if (!members_.sound() || configDirectory == null) {
                            return null;
                        }
                        return new FindRequest(configDirectory);
                    });

    /** Refuses a missing member and copies the lists. */
    public FindRequest {
        Objects.requireNonNull(configDirectory, "configDirectory");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<FindRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("configDirectory", this.configDirectory);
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
        return new Builder().configDirectory(this.configDirectory);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "FindRequest[configDirectory]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String configDirectory;

        private Builder() {}

        /**
         * Sets configDirectory.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder configDirectory(final String value) {
            this.configDirectory = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public FindRequest build() {
            return new FindRequest(Objects.requireNonNull(this.configDirectory, "configDirectory"));
        }
    }
}
