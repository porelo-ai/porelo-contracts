package org.fuin.porelo.contracts.adapter.admin;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The answer of CreateRepository.
 *
 * @param url The member url.
 * @param created The member created.
 */
public record CreateRepositoryAnswer(String url, boolean created) implements WireRecord {

    /** How it is read. */
    public static final Shape<CreateRepositoryAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String url = members_.required("url", Shapes.TEXT);
                        final Boolean created = members_.required("created", Shapes.TRUTH);
                        if (!members_.sound() || url == null || created == null) {
                            return null;
                        }
                        return new CreateRepositoryAnswer(url, created);
                    });

    /** Refuses a missing member and copies the lists. */
    public CreateRepositoryAnswer {
        Objects.requireNonNull(url, "url");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<CreateRepositoryAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("url", this.url);
        document.put("created", this.created);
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
        return new Builder().url(this.url).created(this.created);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "CreateRepositoryAnswer[url, created]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String url;
        private @Nullable Boolean created;

        private Builder() {}

        /**
         * Sets url.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder url(final String value) {
            this.url = value;
            return this;
        }

        /**
         * Sets created.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder created(final boolean value) {
            this.created = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public CreateRepositoryAnswer build() {
            return new CreateRepositoryAnswer(
                    Objects.requireNonNull(this.url, "url"),
                    Objects.requireNonNull(this.created, "created"));
        }
    }
}
