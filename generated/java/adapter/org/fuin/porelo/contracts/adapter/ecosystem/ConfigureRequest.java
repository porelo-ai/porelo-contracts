package org.fuin.porelo.contracts.adapter.ecosystem;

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
 * The request of Configure.
 *
 * @param repositories The member repositories.
 * @param extension The member extension.
 */
public record ConfigureRequest(
        List<Repository> repositories, @Nullable Map<String, @Nullable Object> extension)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<ConfigureRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<Repository> repositories =
                                members_.required("repositories", Shapes.list(Repository.SHAPE));
                        final Map<String, @Nullable Object> extension =
                                members_.optional("extension", Shapes.freeObject());
                        if (!members_.sound() || repositories == null) {
                            return null;
                        }
                        return new ConfigureRequest(repositories, extension);
                    });

    /** Refuses a missing member and copies the lists. */
    public ConfigureRequest {
        repositories = List.copyOf(repositories);
        extension = extension == null ? null : Shapes.copy(extension);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ConfigureRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("repositories", Shapes.each(this.repositories, each1 -> each1.toDocument()));
        if (this.extension != null) {
            document.put("extension", this.extension);
        }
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
        return new Builder().repositories(this.repositories).extension(this.extension);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ConfigureRequest[repositories, extension]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<Repository> repositories;
        private @Nullable Map<String, @Nullable Object> extension;

        private Builder() {}

        /**
         * Sets repositories.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder repositories(final List<Repository> value) {
            this.repositories = value;
            return this;
        }

        /**
         * Sets extension.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder extension(final @Nullable Map<String, @Nullable Object> value) {
            this.extension = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ConfigureRequest build() {
            return new ConfigureRequest(
                    Objects.requireNonNull(this.repositories, "repositories"), this.extension);
        }
    }
}
