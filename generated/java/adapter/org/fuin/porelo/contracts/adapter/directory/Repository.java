package org.fuin.porelo.contracts.adapter.directory;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * One repository of an organization.
 *
 * @param name The member name.
 * @param originalUrl The member originalUrl.
 */
public record Repository(String name, @Nullable String originalUrl) implements WireRecord {

    /** How it is read. */
    public static final Shape<Repository> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String name = members_.required("name", Shapes.TEXT);
                        final String originalUrl = members_.optional("originalUrl", Shapes.TEXT);
                        if (!members_.sound() || name == null) {
                            return null;
                        }
                        return new Repository(name, originalUrl);
                    });

    /** Refuses a missing member and copies the lists. */
    public Repository {
        Objects.requireNonNull(name, "name");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<Repository> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("name", this.name);
        if (this.originalUrl != null) {
            document.put("originalUrl", this.originalUrl);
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
        return new Builder().name(this.name).originalUrl(this.originalUrl);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "Repository[name, originalUrl]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String name;
        private @Nullable String originalUrl;

        private Builder() {}

        /**
         * Sets name.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder name(final String value) {
            this.name = value;
            return this;
        }

        /**
         * Sets originalUrl.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder originalUrl(final @Nullable String value) {
            this.originalUrl = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public Repository build() {
            return new Repository(Objects.requireNonNull(this.name, "name"), this.originalUrl);
        }
    }
}
