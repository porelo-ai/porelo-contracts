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
 * One repository a stock's release has to name, so that its tasks may start there: a repository of
 * an offer that waits for a key, or of an open issue an agent works, those held back included,
 * which stands here before its first task is offered. A key without a release fits every
 * repository.
 *
 * @param repository The name of a project or a repository.
 * @param wanted The tasks that wait for a key there, counted as `keysWanted` counts them, so one
 *     task that works an issue with its blockers counts once; 0 for a repository whose tasks are
 *     not offered yet.
 * @param left The certified keys left in the stock that fit the repository, those without a release
 *     among them; absent where Porelo did not say, as `keysLeft` is, and before a stock exists.
 */
public record ReleaseRepository(String repository, long wanted, @Nullable Long left)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<ReleaseRepository> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String repository = members_.required("repository", Shapes.TEXT);
                        final Long wanted = members_.required("wanted", Shapes.WHOLE);
                        final Long left = members_.optional("left", Shapes.WHOLE);
                        if (!members_.sound() || repository == null || wanted == null) {
                            return null;
                        }
                        return new ReleaseRepository(repository, wanted, left);
                    });

    /** Refuses a missing member and copies the lists. */
    public ReleaseRepository {
        Objects.requireNonNull(repository, "repository");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ReleaseRepository> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("repository", this.repository);
        document.put("wanted", this.wanted);
        if (this.left != null) {
            document.put("left", this.left);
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
        return new Builder().repository(this.repository).wanted(this.wanted).left(this.left);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ReleaseRepository[repository, wanted, left]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String repository;
        private @Nullable Long wanted;
        private @Nullable Long left;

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
         * Sets wanted.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder wanted(final long value) {
            this.wanted = value;
            return this;
        }

        /**
         * Sets left.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder left(final @Nullable Long value) {
            this.left = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ReleaseRepository build() {
            return new ReleaseRepository(
                    Objects.requireNonNull(this.repository, "repository"),
                    Objects.requireNonNull(this.wanted, "wanted"),
                    this.left);
        }
    }
}
