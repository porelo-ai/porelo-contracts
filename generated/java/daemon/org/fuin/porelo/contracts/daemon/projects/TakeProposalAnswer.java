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
 * The answer of TakeProposal.
 *
 * @param repository The repository as it is now.
 * @param draft The project.yml draft, under TOOLS_AND_DRAFT alone.
 */
public record TakeProposalAnswer(DefaultRepository repository, @Nullable String draft)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<TakeProposalAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final DefaultRepository repository =
                                members_.required("repository", DefaultRepository.SHAPE);
                        final String draft = members_.optional("draft", Shapes.TEXT);
                        if (!members_.sound() || repository == null) {
                            return null;
                        }
                        return new TakeProposalAnswer(repository, draft);
                    });

    /** Refuses a missing member and copies the lists. */
    public TakeProposalAnswer {
        Objects.requireNonNull(repository, "repository");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<TakeProposalAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("repository", this.repository.toDocument());
        if (this.draft != null) {
            document.put("draft", this.draft);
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
        return new Builder().repository(this.repository).draft(this.draft);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "TakeProposalAnswer[repository, draft]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable DefaultRepository repository;
        private @Nullable String draft;

        private Builder() {}

        /**
         * Sets repository.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder repository(final DefaultRepository value) {
            this.repository = value;
            return this;
        }

        /**
         * Sets draft.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder draft(final @Nullable String value) {
            this.draft = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public TakeProposalAnswer build() {
            return new TakeProposalAnswer(
                    Objects.requireNonNull(this.repository, "repository"), this.draft);
        }
    }
}
