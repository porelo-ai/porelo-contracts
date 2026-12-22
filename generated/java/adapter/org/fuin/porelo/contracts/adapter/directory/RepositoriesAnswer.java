package org.fuin.porelo.contracts.adapter.directory;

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
 * The answer of Repositories.
 *
 * @param repositories The member repositories.
 * @param cursor The member cursor.
 */
public record RepositoriesAnswer(List<Repository> repositories, @Nullable String cursor)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<RepositoriesAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<Repository> repositories =
                                members_.required("repositories", Shapes.list(Repository.SHAPE));
                        final String cursor = members_.optional("cursor", Shapes.TEXT);
                        if (!members_.sound() || repositories == null) {
                            return null;
                        }
                        return new RepositoriesAnswer(repositories, cursor);
                    });

    /** Refuses a missing member and copies the lists. */
    public RepositoriesAnswer {
        repositories = List.copyOf(repositories);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<RepositoriesAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("repositories", Shapes.each(this.repositories, each1 -> each1.toDocument()));
        if (this.cursor != null) {
            document.put("cursor", this.cursor);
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
        return new Builder().repositories(this.repositories).cursor(this.cursor);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "RepositoriesAnswer[repositories, cursor]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<Repository> repositories;
        private @Nullable String cursor;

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
         * Sets cursor.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder cursor(final @Nullable String value) {
            this.cursor = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public RepositoriesAnswer build() {
            return new RepositoriesAnswer(
                    Objects.requireNonNull(this.repositories, "repositories"), this.cursor);
        }
    }
}
