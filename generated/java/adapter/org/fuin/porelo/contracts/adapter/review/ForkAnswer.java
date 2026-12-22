package org.fuin.porelo.contracts.adapter.review;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The answer of Fork.
 *
 * @param repository The member repository.
 * @param forked The member forked.
 */
public record ForkAnswer(String repository, boolean forked) implements WireRecord {

    /** How it is read. */
    public static final Shape<ForkAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String repository = members_.required("repository", Shapes.TEXT);
                        final Boolean forked = members_.required("forked", Shapes.TRUTH);
                        if (!members_.sound() || repository == null || forked == null) {
                            return null;
                        }
                        return new ForkAnswer(repository, forked);
                    });

    /** Refuses a missing member and copies the lists. */
    public ForkAnswer {
        Objects.requireNonNull(repository, "repository");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ForkAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("repository", this.repository);
        document.put("forked", this.forked);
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
        return new Builder().repository(this.repository).forked(this.forked);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ForkAnswer[repository, forked]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String repository;
        private @Nullable Boolean forked;

        private Builder() {}

        /**
         * Sets repository.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder repository(final String value) {
            this.repository = value;
            return this;
        }

        /**
         * Sets forked.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder forked(final boolean value) {
            this.forked = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ForkAnswer build() {
            return new ForkAnswer(
                    Objects.requireNonNull(this.repository, "repository"),
                    Objects.requireNonNull(this.forked, "forked"));
        }
    }
}
