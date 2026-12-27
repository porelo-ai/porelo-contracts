package org.fuin.porelo.contracts.daemon.projects;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The answer of AddToDefault.
 *
 * @param repository The entry, new or already there; never looked for by the address that was sent.
 */
public record AddToDefaultAnswer(DefaultRepository repository) implements WireRecord {

    /** How it is read. */
    public static final Shape<AddToDefaultAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final DefaultRepository repository =
                                members_.required("repository", DefaultRepository.SHAPE);
                        if (!members_.sound() || repository == null) {
                            return null;
                        }
                        return new AddToDefaultAnswer(repository);
                    });

    /** Refuses a missing member and copies the lists. */
    public AddToDefaultAnswer {
        Objects.requireNonNull(repository, "repository");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<AddToDefaultAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("repository", this.repository.toDocument());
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
        return new Builder().repository(this.repository);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "AddToDefaultAnswer[repository]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable DefaultRepository repository;

        private Builder() {}

        /**
         * Sets repository.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder repository(final DefaultRepository value) {
            this.repository = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public AddToDefaultAnswer build() {
            return new AddToDefaultAnswer(Objects.requireNonNull(this.repository, "repository"));
        }
    }
}
