package org.fuin.porelo.contracts.adapter.issues;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * Who wrote it.
 *
 * @param name The member name.
 * @param standing How an author stands to the repository. One of `owner`, `member`, `collaborator`,
 *     `contributor`, `none`.
 */
public record Author(String name, Standing standing) implements WireRecord {

    /** How it is read. */
    public static final Shape<Author> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String name = members_.required("name", Shapes.TEXT);
                        final Standing standing =
                                members_.required("standing", Shapes.word(Standing::of));
                        if (!members_.sound() || name == null || standing == null) {
                            return null;
                        }
                        return new Author(name, standing);
                    });

    /** Refuses a missing member and copies the lists. */
    public Author {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(standing, "standing");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<Author> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("name", this.name);
        document.put("standing", this.standing.text());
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
        return new Builder().name(this.name).standing(this.standing);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "Author[name, standing]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String name;
        private @Nullable Standing standing;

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
         * Sets standing.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder standing(final Standing value) {
            this.standing = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public Author build() {
            return new Author(
                    Objects.requireNonNull(this.name, "name"),
                    Objects.requireNonNull(this.standing, "standing"));
        }
    }
}
