package org.fuin.porelo.contracts.daemon.projects;

import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The request of AddToDefault: exactly one of upstream and checkout; both or neither is
 * InvalidParameter.
 *
 * @param upstream An address its history comes from and its approved work goes to: ssh or https, or
 *     a path on this machine.
 * @param name What to call it. Default: after its address.
 * @param checkout A checkout on this machine to enter: an absolute path in it. The entry is the one
 *     a start in that checkout makes on the command line: source is CHECKOUT, upstream and checkout
 *     are the checkout's top folder, and remote is its origin without a credential, "" when it has
 *     none. What KeepSubtreeSource kept for its subtrees, or Porelo made it with, is then kept for
 *     the repository in 'default' too, so a start there does not ask for it again - also for an
 *     entry already there. A directory the entry has an address for stays as it is, and an address
 *     only suggested is never taken over. Refused, with nothing added or kept, as NoSuchCheckout
 *     when the path is in no checkout, and as InvalidParameter naming checkout when the checkout
 *     holds no commit yet. A call made before CanStart lets its answer count what is taken over.
 */
public record AddToDefaultRequest(
        @Nullable String upstream, @Nullable String name, @Nullable String checkout)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<AddToDefaultRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String upstream = members_.optional("upstream", Shapes.TEXT);
                        final String name = members_.optional("name", Shapes.TEXT);
                        final String checkout = members_.optional("checkout", Shapes.TEXT);
                        if (!members_.sound()) {
                            return null;
                        }
                        return new AddToDefaultRequest(upstream, name, checkout);
                    });

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<AddToDefaultRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        if (this.upstream != null) {
            document.put("upstream", this.upstream);
        }
        if (this.name != null) {
            document.put("name", this.name);
        }
        if (this.checkout != null) {
            document.put("checkout", this.checkout);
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
        return new Builder().upstream(this.upstream).name(this.name).checkout(this.checkout);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "AddToDefaultRequest[upstream, name, checkout]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String upstream;
        private @Nullable String name;
        private @Nullable String checkout;

        private Builder() {}

        /**
         * Sets upstream.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder upstream(final @Nullable String value) {
            this.upstream = value;
            return this;
        }

        /**
         * Sets name.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder name(final @Nullable String value) {
            this.name = value;
            return this;
        }

        /**
         * Sets checkout.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder checkout(final @Nullable String value) {
            this.checkout = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public AddToDefaultRequest build() {
            return new AddToDefaultRequest(this.upstream, this.name, this.checkout);
        }
    }
}
