package org.fuin.porelo.contracts.daemon.machine;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The answer of Checkout.
 *
 * @param path The member path.
 * @param branch The member branch.
 * @param origin The member origin.
 * @param central Where an online task from this checkout would send its work: the central address
 *     the checkout's own files configure, else its origin, without a credential; "" when there is
 *     neither.
 */
public record CheckoutAnswer(String path, String branch, String origin, String central)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<CheckoutAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String path = members_.required("path", Shapes.TEXT);
                        final String branch = members_.required("branch", Shapes.TEXT);
                        final String origin = members_.required("origin", Shapes.TEXT);
                        final String central = members_.required("central", Shapes.TEXT);
                        if (!members_.sound()
                                || path == null
                                || branch == null
                                || origin == null
                                || central == null) {
                            return null;
                        }
                        return new CheckoutAnswer(path, branch, origin, central);
                    });

    /** Refuses a missing member and copies the lists. */
    public CheckoutAnswer {
        Objects.requireNonNull(path, "path");
        Objects.requireNonNull(branch, "branch");
        Objects.requireNonNull(origin, "origin");
        Objects.requireNonNull(central, "central");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<CheckoutAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("path", this.path);
        document.put("branch", this.branch);
        document.put("origin", this.origin);
        document.put("central", this.central);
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
                .path(this.path)
                .branch(this.branch)
                .origin(this.origin)
                .central(this.central);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "CheckoutAnswer[path, branch, origin, central]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String path;
        private @Nullable String branch;
        private @Nullable String origin;
        private @Nullable String central;

        private Builder() {}

        /**
         * Sets path.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder path(final String value) {
            this.path = value;
            return this;
        }

        /**
         * Sets branch.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder branch(final String value) {
            this.branch = value;
            return this;
        }

        /**
         * Sets origin.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder origin(final String value) {
            this.origin = value;
            return this;
        }

        /**
         * Sets central.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder central(final String value) {
            this.central = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public CheckoutAnswer build() {
            return new CheckoutAnswer(
                    Objects.requireNonNull(this.path, "path"),
                    Objects.requireNonNull(this.branch, "branch"),
                    Objects.requireNonNull(this.origin, "origin"),
                    Objects.requireNonNull(this.central, "central"));
        }
    }
}
