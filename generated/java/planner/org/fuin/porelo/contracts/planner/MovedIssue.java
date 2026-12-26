package org.fuin.porelo.contracts.planner;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * An issue a batch moves, or one a warning names, with its state now and after the batch.
 *
 * @param id An issue's identifier, as the project's tracker or its local store names it, such as
 *     `web#502` or `NOMBA-123456`: a letter or digit first, then letters, digits, `.`, `_`, `#` and
 *     `-`, without `..`, at most 128 characters. Only the store knows its form, so a reader
 *     compares it as a whole and takes nothing out of it; the order is its `sortKey`, the short
 *     form to show its `shortName`.
 * @param repository The name of a project or a repository.
 * @param from The member from.
 * @param to The member to.
 */
public record MovedIssue(String id, String repository, String from, String to)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<MovedIssue> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String id = members_.required("id", Shapes.TEXT);
                        final String repository = members_.required("repository", Shapes.TEXT);
                        final String from = members_.required("from", Shapes.TEXT);
                        final String to = members_.required("to", Shapes.TEXT);
                        if (!members_.sound()
                                || id == null
                                || repository == null
                                || from == null
                                || to == null) {
                            return null;
                        }
                        return new MovedIssue(id, repository, from, to);
                    });

    /** Refuses a missing member and copies the lists. */
    public MovedIssue {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(repository, "repository");
        Objects.requireNonNull(from, "from");
        Objects.requireNonNull(to, "to");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<MovedIssue> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("id", this.id);
        document.put("repository", this.repository);
        document.put("from", this.from);
        document.put("to", this.to);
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
        return new Builder().id(this.id).repository(this.repository).from(this.from).to(this.to);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "MovedIssue[id, repository, from, to]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String id;
        private @Nullable String repository;
        private @Nullable String from;
        private @Nullable String to;

        private Builder() {}

        /**
         * Sets id.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder id(final String value) {
            this.id = value;
            return this;
        }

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
         * Sets from.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder from(final String value) {
            this.from = value;
            return this;
        }

        /**
         * Sets to.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder to(final String value) {
            this.to = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public MovedIssue build() {
            return new MovedIssue(
                    Objects.requireNonNull(this.id, "id"),
                    Objects.requireNonNull(this.repository, "repository"),
                    Objects.requireNonNull(this.from, "from"),
                    Objects.requireNonNull(this.to, "to"));
        }
    }
}
