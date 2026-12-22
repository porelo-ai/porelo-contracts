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
 * The request of AddToDefault.
 *
 * @param upstream Where its approved work goes: an ssh or https address, or a path on this machine.
 * @param name What to call it. Default: after its address.
 * @param checkout The checkout on this machine the repository was found by: an absolute path in it.
 *     What KeepSubtreeSource kept for its subtrees, or Porelo made it with, is then kept for the
 *     repository in 'default' too, so a start there does not ask for it again - also for an entry
 *     already there. A directory the entry has an address for stays as it is, and an address only
 *     suggested is never taken over. Refused, with nothing added or kept, as NoSuchCheckout when
 *     the path is in no checkout, and as NotThatCheckout unless the checkout is the upstream itself
 *     or its origin is the same repository as the upstream. Absent: nothing is taken over. A call
 *     made before CanStart lets its answer count what is taken over.
 */
public record AddToDefaultRequest(String upstream, @Nullable String name, @Nullable String checkout)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<AddToDefaultRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String upstream = members_.required("upstream", Shapes.TEXT);
                        final String name = members_.optional("name", Shapes.TEXT);
                        final String checkout = members_.optional("checkout", Shapes.TEXT);
                        if (!members_.sound() || upstream == null) {
                            return null;
                        }
                        return new AddToDefaultRequest(upstream, name, checkout);
                    });

    /** Refuses a missing member and copies the lists. */
    public AddToDefaultRequest {
        Objects.requireNonNull(upstream, "upstream");
    }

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
        document.put("upstream", this.upstream);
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
         * @param value The value.
         * @return This builder.
         */
        public Builder upstream(final String value) {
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
            return new AddToDefaultRequest(
                    Objects.requireNonNull(this.upstream, "upstream"), this.name, this.checkout);
        }
    }
}
