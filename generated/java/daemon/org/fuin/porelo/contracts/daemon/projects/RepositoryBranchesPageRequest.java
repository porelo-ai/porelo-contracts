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
 * The request of RepositoryBranchesPage.
 *
 * @param reading The member reading.
 * @param from The member from.
 */
public record RepositoryBranchesPageRequest(String reading, long from) implements WireRecord {

    /** How it is read. */
    public static final Shape<RepositoryBranchesPageRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String reading = members_.required("reading", Shapes.TEXT);
                        final Long from = members_.required("from", Shapes.WHOLE);
                        if (!members_.sound() || reading == null || from == null) {
                            return null;
                        }
                        return new RepositoryBranchesPageRequest(reading, from);
                    });

    /** Refuses a missing member and copies the lists. */
    public RepositoryBranchesPageRequest {
        Objects.requireNonNull(reading, "reading");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<RepositoryBranchesPageRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("reading", this.reading);
        document.put("from", this.from);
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
        return new Builder().reading(this.reading).from(this.from);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "RepositoryBranchesPageRequest[reading, from]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String reading;
        private @Nullable Long from;

        private Builder() {}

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
         * Sets from.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder from(final long value) {
            this.from = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public RepositoryBranchesPageRequest build() {
            return new RepositoryBranchesPageRequest(
                    Objects.requireNonNull(this.reading, "reading"),
                    Objects.requireNonNull(this.from, "from"));
        }
    }
}
