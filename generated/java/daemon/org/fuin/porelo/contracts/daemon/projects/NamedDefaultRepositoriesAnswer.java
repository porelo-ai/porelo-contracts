package org.fuin.porelo.contracts.daemon.projects;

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
 * The answer of NamedDefaultRepositories.
 *
 * @param repositories The member repositories.
 */
public record NamedDefaultRepositoriesAnswer(List<NamedDefaultRepository> repositories)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<NamedDefaultRepositoriesAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<NamedDefaultRepository> repositories =
                                members_.required(
                                        "repositories", Shapes.list(NamedDefaultRepository.SHAPE));
                        if (!members_.sound() || repositories == null) {
                            return null;
                        }
                        return new NamedDefaultRepositoriesAnswer(repositories);
                    });

    /** Refuses a missing member and copies the lists. */
    public NamedDefaultRepositoriesAnswer {
        repositories = List.copyOf(repositories);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<NamedDefaultRepositoriesAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("repositories", Shapes.each(this.repositories, each1 -> each1.toDocument()));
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
        return new Builder().repositories(this.repositories);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "NamedDefaultRepositoriesAnswer[repositories]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<NamedDefaultRepository> repositories;

        private Builder() {}

        /**
         * Sets repositories.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder repositories(final List<NamedDefaultRepository> value) {
            this.repositories = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public NamedDefaultRepositoriesAnswer build() {
            return new NamedDefaultRepositoriesAnswer(
                    Objects.requireNonNull(this.repositories, "repositories"));
        }
    }
}
