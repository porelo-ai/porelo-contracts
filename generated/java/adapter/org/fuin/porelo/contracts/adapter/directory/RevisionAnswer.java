package org.fuin.porelo.contracts.adapter.directory;

import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The answer of Revision.
 *
 * @param commit The member commit.
 */
public record RevisionAnswer(@Nullable String commit) implements WireRecord {

    /** How it is read. */
    public static final Shape<RevisionAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String commit = members_.optional("commit", Shapes.TEXT);
                        if (!members_.sound()) {
                            return null;
                        }
                        return new RevisionAnswer(commit);
                    });

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<RevisionAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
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
        return new Builder().commit(this.commit);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "RevisionAnswer[commit]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String commit;

        private Builder() {}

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
        public RevisionAnswer build() {
            return new RevisionAnswer(this.commit);
        }
    }
}
