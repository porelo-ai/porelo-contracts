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
 * The answer of ForgeRepositories.
 *
 * @param repositories The member repositories.
 * @param refused The member refused.
 * @param reading The member reading.
 * @param paged How much of an answer there is when its reply holds only the first rows.
 */
public record ForgeRepositoriesAnswer(
        List<ForgeRepository> repositories,
        List<ForgeRefusal> refused,
        String reading,
        @Nullable ForgePaged paged)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<ForgeRepositoriesAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<ForgeRepository> repositories =
                                members_.required(
                                        "repositories", Shapes.list(ForgeRepository.SHAPE));
                        final List<ForgeRefusal> refused =
                                members_.required("refused", Shapes.list(ForgeRefusal.SHAPE));
                        final String reading = members_.required("reading", Shapes.TEXT);
                        final ForgePaged paged = members_.optional("paged", ForgePaged.SHAPE);
                        if (!members_.sound()
                                || repositories == null
                                || refused == null
                                || reading == null) {
                            return null;
                        }
                        return new ForgeRepositoriesAnswer(repositories, refused, reading, paged);
                    });

    /** Refuses a missing member and copies the lists. */
    public ForgeRepositoriesAnswer {
        repositories = List.copyOf(repositories);
        refused = List.copyOf(refused);
        Objects.requireNonNull(reading, "reading");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ForgeRepositoriesAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("repositories", Shapes.each(this.repositories, each1 -> each1.toDocument()));
        document.put("refused", Shapes.each(this.refused, each1 -> each1.toDocument()));
        document.put("reading", this.reading);
        if (this.paged != null) {
            document.put("paged", this.paged.toDocument());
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
        return new Builder()
                .repositories(this.repositories)
                .refused(this.refused)
                .reading(this.reading)
                .paged(this.paged);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ForgeRepositoriesAnswer[repositories, refused, reading, paged]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<ForgeRepository> repositories;
        private @Nullable List<ForgeRefusal> refused;
        private @Nullable String reading;
        private @Nullable ForgePaged paged;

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
         * Sets refused.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder refused(final List<ForgeRefusal> value) {
            this.refused = value;
            return this;
        }

        /**
         * Sets reading.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder reading(final String value) {
            this.reading = value;
            return this;
        }

        /**
         * Sets paged.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder paged(final @Nullable ForgePaged value) {
            this.paged = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ForgeRepositoriesAnswer build() {
            return new ForgeRepositoriesAnswer(
                    Objects.requireNonNull(this.repositories, "repositories"),
                    Objects.requireNonNull(this.refused, "refused"),
                    Objects.requireNonNull(this.reading, "reading"),
                    this.paged);
        }
    }
}
