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
 * The answer of ForgeRepositoriesPage.
 *
 * @param repositories The member repositories.
 * @param next The member next.
 */
public record ForgeRepositoriesPageAnswer(List<ForgeRepository> repositories, @Nullable Long next)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<ForgeRepositoriesPageAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<ForgeRepository> repositories =
                                members_.required(
                                        "repositories", Shapes.list(ForgeRepository.SHAPE));
                        final Long next = members_.optional("next", Shapes.WHOLE);
                        if (!members_.sound() || repositories == null) {
                            return null;
                        }
                        return new ForgeRepositoriesPageAnswer(repositories, next);
                    });

    /** Refuses a missing member and copies the lists. */
    public ForgeRepositoriesPageAnswer {
        repositories = List.copyOf(repositories);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ForgeRepositoriesPageAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("repositories", Shapes.each(this.repositories, each1 -> each1.toDocument()));
        if (this.next != null) {
            document.put("next", this.next);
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
        return new Builder().repositories(this.repositories).next(this.next);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ForgeRepositoriesPageAnswer[repositories, next]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<ForgeRepository> repositories;
        private @Nullable Long next;

        private Builder() {}

        /**
         * Sets repositories.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder repositories(final List<ForgeRepository> value) {
            this.repositories = value;
            return this;
        }

        /**
         * Sets next.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder next(final @Nullable Long value) {
            this.next = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ForgeRepositoriesPageAnswer build() {
            return new ForgeRepositoriesPageAnswer(
                    Objects.requireNonNull(this.repositories, "repositories"), this.next);
        }
    }
}
