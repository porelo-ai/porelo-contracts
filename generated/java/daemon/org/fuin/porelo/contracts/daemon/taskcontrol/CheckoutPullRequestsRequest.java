package org.fuin.porelo.contracts.daemon.taskcontrol;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The request of CheckoutPullRequests.
 *
 * @param checkout The checkout's path on this machine; one that is not absolute is
 *     InvalidParameter.
 * @param branch The branch the pull requests are open from; "" is InvalidParameter.
 * @param cursor From the previous answer's cursor; absent for the first page.
 */
public record CheckoutPullRequestsRequest(String checkout, String branch, @Nullable String cursor)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<CheckoutPullRequestsRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String checkout = members_.required("checkout", Shapes.TEXT);
                        final String branch = members_.required("branch", Shapes.TEXT);
                        final String cursor = members_.optional("cursor", Shapes.TEXT);
                        if (!members_.sound() || checkout == null || branch == null) {
                            return null;
                        }
                        return new CheckoutPullRequestsRequest(checkout, branch, cursor);
                    });

    /** Refuses a missing member and copies the lists. */
    public CheckoutPullRequestsRequest {
        Objects.requireNonNull(checkout, "checkout");
        Objects.requireNonNull(branch, "branch");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<CheckoutPullRequestsRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("checkout", this.checkout);
        document.put("branch", this.branch);
        if (this.cursor != null) {
            document.put("cursor", this.cursor);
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
        return new Builder().checkout(this.checkout).branch(this.branch).cursor(this.cursor);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "CheckoutPullRequestsRequest[checkout, branch, cursor]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String checkout;
        private @Nullable String branch;
        private @Nullable String cursor;

        private Builder() {}

        /**
         * Sets checkout.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder checkout(final String value) {
            this.checkout = value;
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
         * Sets cursor.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder cursor(final @Nullable String value) {
            this.cursor = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public CheckoutPullRequestsRequest build() {
            return new CheckoutPullRequestsRequest(
                    Objects.requireNonNull(this.checkout, "checkout"),
                    Objects.requireNonNull(this.branch, "branch"),
                    this.cursor);
        }
    }
}
