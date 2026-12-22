package org.fuin.porelo.contracts.adapter.ecosystem;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The request of OfferedSecret.
 *
 * @param directory The member directory.
 * @param home The member home.
 * @param id The member id.
 */
public record OfferedSecretRequest(String directory, String home, String id) implements WireRecord {

    /** How it is read. */
    public static final Shape<OfferedSecretRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String directory = members_.required("directory", Shapes.TEXT);
                        final String home = members_.required("home", Shapes.TEXT);
                        final String id = members_.required("id", Shapes.TEXT);
                        if (!members_.sound() || directory == null || home == null || id == null) {
                            return null;
                        }
                        return new OfferedSecretRequest(directory, home, id);
                    });

    /** Refuses a missing member and copies the lists. */
    public OfferedSecretRequest {
        Objects.requireNonNull(directory, "directory");
        Objects.requireNonNull(home, "home");
        Objects.requireNonNull(id, "id");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<OfferedSecretRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("directory", this.directory);
        document.put("home", this.home);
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
        return new Builder().directory(this.directory).home(this.home).id(this.id);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "OfferedSecretRequest[directory, home, id]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String directory;
        private @Nullable String home;
        private @Nullable String id;

        private Builder() {}

        /**
         * Sets directory.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder directory(final String value) {
            this.directory = value;
            return this;
        }

        /**
         * Sets home.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder home(final String value) {
            this.home = value;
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
        public OfferedSecretRequest build() {
            return new OfferedSecretRequest(
                    Objects.requireNonNull(this.directory, "directory"),
                    Objects.requireNonNull(this.home, "home"),
                    Objects.requireNonNull(this.id, "id"));
        }
    }
}
