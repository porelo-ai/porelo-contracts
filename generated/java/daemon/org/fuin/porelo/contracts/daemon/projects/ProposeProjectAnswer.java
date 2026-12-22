package org.fuin.porelo.contracts.daemon.projects;

import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The answer of ProposeProject.
 *
 * @param adapter One adapter's answer, in every reply but the last.
 * @param proposal The merged proposal, in the last reply alone.
 */
public record ProposeProjectAnswer(@Nullable ProposalAdapter adapter, @Nullable Proposal proposal)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<ProposeProjectAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final ProposalAdapter adapter =
                                members_.optional("adapter", ProposalAdapter.SHAPE);
                        final Proposal proposal = members_.optional("proposal", Proposal.SHAPE);
                        if (!members_.sound()) {
                            return null;
                        }
                        return new ProposeProjectAnswer(adapter, proposal);
                    });

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ProposeProjectAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        if (this.adapter != null) {
            document.put("adapter", this.adapter.toDocument());
        }
        if (this.proposal != null) {
            document.put("proposal", this.proposal.toDocument());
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
        return new Builder().adapter(this.adapter).proposal(this.proposal);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ProposeProjectAnswer[adapter, proposal]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable ProposalAdapter adapter;
        private @Nullable Proposal proposal;

        private Builder() {}

        /**
         * Sets adapter.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder adapter(final @Nullable ProposalAdapter value) {
            this.adapter = value;
            return this;
        }

        /**
         * Sets proposal.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder proposal(final @Nullable Proposal value) {
            this.proposal = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ProposeProjectAnswer build() {
            return new ProposeProjectAnswer(this.adapter, this.proposal);
        }
    }
}
