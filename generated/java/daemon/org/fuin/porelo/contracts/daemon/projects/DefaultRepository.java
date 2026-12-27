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
 * One repository of 'default'.
 *
 * @param name What Start's 'repository' takes.
 * @param upstream Where its approved work goes.
 * @param checkout The checkout on this machine it was added from, whose own files give its
 *     settings; "" when it was added by address.
 * @param source Where its history comes from and its approved work goes, one place both ways:
 *     CHECKOUT (the checkout it was started in, whose remote the person pulls and pushes
 *     themselves; upstream is then that checkout's path) or REMOTE (an address). The entry an
 *     online task from a checkout works on is REMOTE too: upstream is then the central address, and
 *     checkout still names the checkout whose own files give its settings.
 * @param remote The checkout's origin when it was added from one, shown only and never reached;
 *     else the address.
 * @param claimedBy The placed project that names the same repository, or "". It changes nothing
 *     here: a task goes into that project only when its start names it.
 * @param proposal Whether a proposal is still to be offered for it: UNASKED (never answered), ASKED
 *     (TakeProposal took the person's answer, whichever it was) or CONFIGURED (a porelo.yml or
 *     .porelo.yml in its checkout, or a project of the organization naming it). CONFIGURED is
 *     worked out from what is there each time it is asked, never recorded, so no client derives
 *     whether to ask. An older daemon sends no such field.
 */
public record DefaultRepository(
        String name,
        String upstream,
        String checkout,
        String source,
        String remote,
        String claimedBy,
        String proposal)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<DefaultRepository> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String name = members_.required("name", Shapes.TEXT);
                        final String upstream = members_.required("upstream", Shapes.TEXT);
                        final String checkout = members_.required("checkout", Shapes.TEXT);
                        final String source = members_.required("source", Shapes.TEXT);
                        final String remote = members_.required("remote", Shapes.TEXT);
                        final String claimedBy = members_.required("claimedBy", Shapes.TEXT);
                        final String proposal = members_.required("proposal", Shapes.TEXT);
                        if (!members_.sound()
                                || name == null
                                || upstream == null
                                || checkout == null
                                || source == null
                                || remote == null
                                || claimedBy == null
                                || proposal == null) {
                            return null;
                        }
                        return new DefaultRepository(
                                name, upstream, checkout, source, remote, claimedBy, proposal);
                    });

    /** Refuses a missing member and copies the lists. */
    public DefaultRepository {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(upstream, "upstream");
        Objects.requireNonNull(checkout, "checkout");
        Objects.requireNonNull(source, "source");
        Objects.requireNonNull(remote, "remote");
        Objects.requireNonNull(claimedBy, "claimedBy");
        Objects.requireNonNull(proposal, "proposal");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<DefaultRepository> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("name", this.name);
        document.put("upstream", this.upstream);
        document.put("checkout", this.checkout);
        document.put("source", this.source);
        document.put("remote", this.remote);
        document.put("claimedBy", this.claimedBy);
        document.put("proposal", this.proposal);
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
                .name(this.name)
                .upstream(this.upstream)
                .checkout(this.checkout)
                .source(this.source)
                .remote(this.remote)
                .claimedBy(this.claimedBy)
                .proposal(this.proposal);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "DefaultRepository[name, upstream, checkout, source, remote, claimedBy, proposal]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String name;
        private @Nullable String upstream;
        private @Nullable String checkout;
        private @Nullable String source;
        private @Nullable String remote;
        private @Nullable String claimedBy;
        private @Nullable String proposal;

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
         * Sets source.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder source(final String value) {
            this.source = value;
            return this;
        }

        /**
         * Sets remote.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder remote(final String value) {
            this.remote = value;
            return this;
        }

        /**
         * Sets claimedBy.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder claimedBy(final String value) {
            this.claimedBy = value;
            return this;
        }

        /**
         * Sets proposal.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder proposal(final String value) {
            this.proposal = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public DefaultRepository build() {
            return new DefaultRepository(
                    Objects.requireNonNull(this.name, "name"),
                    Objects.requireNonNull(this.upstream, "upstream"),
                    Objects.requireNonNull(this.checkout, "checkout"),
                    Objects.requireNonNull(this.source, "source"),
                    Objects.requireNonNull(this.remote, "remote"),
                    Objects.requireNonNull(this.claimedBy, "claimedBy"),
                    Objects.requireNonNull(this.proposal, "proposal"));
        }
    }
}
