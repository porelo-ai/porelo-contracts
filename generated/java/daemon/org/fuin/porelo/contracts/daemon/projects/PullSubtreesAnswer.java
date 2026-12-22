package org.fuin.porelo.contracts.daemon.projects;

import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The answer of PullSubtrees.
 *
 * @param directory The member directory.
 * @param state What became of pulling one directory. One of `pulling`, `pulled`, `unchanged`,
 *     `failed`.
 * @param detail The member detail.
 * @param commit The member commit.
 */
public record PullSubtreesAnswer(
        @Nullable String directory,
        @Nullable String state,
        @Nullable String detail,
        @Nullable String commit)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<PullSubtreesAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String directory = members_.optional("directory", Shapes.TEXT);
                        final String state = members_.optional("state", Shapes.TEXT);
                        final String detail = members_.optional("detail", Shapes.TEXT);
                        final String commit = members_.optional("commit", Shapes.TEXT);
                        if (!members_.sound()) {
                            return null;
                        }
                        return new PullSubtreesAnswer(directory, state, detail, commit);
                    });

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PullSubtreesAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        if (this.directory != null) {
            document.put("directory", this.directory);
        }
        if (this.state != null) {
            document.put("state", this.state);
        }
        if (this.detail != null) {
            document.put("detail", this.detail);
        }
        if (this.commit != null) {
            document.put("commit", this.commit);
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
                .directory(this.directory)
                .state(this.state)
                .detail(this.detail)
                .commit(this.commit);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PullSubtreesAnswer[directory, state, detail, commit]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String directory;
        private @Nullable String state;
        private @Nullable String detail;
        private @Nullable String commit;

        private Builder() {}

        /**
         * Sets directory.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder directory(final @Nullable String value) {
            this.directory = value;
            return this;
        }

        /**
         * Sets state.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder state(final @Nullable String value) {
            this.state = value;
            return this;
        }

        /**
         * Sets detail.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder detail(final @Nullable String value) {
            this.detail = value;
            return this;
        }

        /**
         * Sets commit.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder commit(final @Nullable String value) {
            this.commit = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PullSubtreesAnswer build() {
            return new PullSubtreesAnswer(this.directory, this.state, this.detail, this.commit);
        }
    }
}
