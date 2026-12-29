package org.fuin.porelo.contracts.daemon.projects;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * What the adapters' answers make together.
 *
 * @param repository The repository's name in the draft.
 * @param upstream Where a task of the drafted project takes it from, or absent when the checkout
 *     names no address that can be kept.
 * @param draft The project.yml draft, as it would be written: read back through the project file's
 *     reader before it is answered.
 * @param values Every value an adapter found, but a credential.
 * @param disagreements Keys two adapters gave different values for; left out of the draft. Never a
 *     value of the part VIEW: there `true` wins and stands in the draft.
 * @param unplaced What an adapter read and could place nowhere.
 * @param notPlaced Values found but left out of the draft: unknown, or running into another.
 * @param refused Why a value was refused from the draft, one sentence each.
 * @param notes What an adapter could not look up, where what it read stands; one sentence each.
 */
public record Proposal(
        String repository,
        @Nullable String upstream,
        String draft,
        List<ProposedValue> values,
        List<Disagreement> disagreements,
        List<ProposalUnplaced> unplaced,
        List<ProposedValue> notPlaced,
        List<String> refused,
        List<String> notes)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<Proposal> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String repository = members_.required("repository", Shapes.TEXT);
                        final String upstream = members_.optional("upstream", Shapes.TEXT);
                        final String draft = members_.required("draft", Shapes.TEXT);
                        final List<ProposedValue> values =
                                members_.required("values", Shapes.list(ProposedValue.SHAPE));
                        final List<Disagreement> disagreements =
                                members_.required("disagreements", Shapes.list(Disagreement.SHAPE));
                        final List<ProposalUnplaced> unplaced =
                                members_.required("unplaced", Shapes.list(ProposalUnplaced.SHAPE));
                        final List<ProposedValue> notPlaced =
                                members_.required("notPlaced", Shapes.list(ProposedValue.SHAPE));
                        final List<String> refused =
                                members_.required("refused", Shapes.list(Shapes.TEXT));
                        final List<String> notes =
                                members_.required("notes", Shapes.list(Shapes.TEXT));
                        if (!members_.sound()
                                || repository == null
                                || draft == null
                                || values == null
                                || disagreements == null
                                || unplaced == null
                                || notPlaced == null
                                || refused == null
                                || notes == null) {
                            return null;
                        }
                        return new Proposal(
                                repository,
                                upstream,
                                draft,
                                values,
                                disagreements,
                                unplaced,
                                notPlaced,
                                refused,
                                notes);
                    });

    /** Refuses a missing member and copies the lists. */
    public Proposal {
        Objects.requireNonNull(repository, "repository");
        Objects.requireNonNull(draft, "draft");
        values = List.copyOf(values);
        disagreements = List.copyOf(disagreements);
        unplaced = List.copyOf(unplaced);
        notPlaced = List.copyOf(notPlaced);
        refused = List.copyOf(refused);
        notes = List.copyOf(notes);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<Proposal> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("repository", this.repository);
        if (this.upstream != null) {
            document.put("upstream", this.upstream);
        }
        document.put("draft", this.draft);
        document.put("values", Shapes.each(this.values, each1 -> each1.toDocument()));
        document.put("disagreements", Shapes.each(this.disagreements, each1 -> each1.toDocument()));
        document.put("unplaced", Shapes.each(this.unplaced, each1 -> each1.toDocument()));
        document.put("notPlaced", Shapes.each(this.notPlaced, each1 -> each1.toDocument()));
        document.put("refused", this.refused);
        document.put("notes", this.notes);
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
                .repository(this.repository)
                .upstream(this.upstream)
                .draft(this.draft)
                .values(this.values)
                .disagreements(this.disagreements)
                .unplaced(this.unplaced)
                .notPlaced(this.notPlaced)
                .refused(this.refused)
                .notes(this.notes);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "Proposal[repository, upstream, draft, values, disagreements, unplaced, notPlaced,"
                   + " refused, notes]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String repository;
        private @Nullable String upstream;
        private @Nullable String draft;
        private @Nullable List<ProposedValue> values;
        private @Nullable List<Disagreement> disagreements;
        private @Nullable List<ProposalUnplaced> unplaced;
        private @Nullable List<ProposedValue> notPlaced;
        private @Nullable List<String> refused;
        private @Nullable List<String> notes;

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
         * Sets draft.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder draft(final String value) {
            this.draft = value;
            return this;
        }

        /**
         * Sets values.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder values(final List<ProposedValue> value) {
            this.values = value;
            return this;
        }

        /**
         * Sets disagreements.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder disagreements(final List<Disagreement> value) {
            this.disagreements = value;
            return this;
        }

        /**
         * Sets unplaced.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder unplaced(final List<ProposalUnplaced> value) {
            this.unplaced = value;
            return this;
        }

        /**
         * Sets notPlaced.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder notPlaced(final List<ProposedValue> value) {
            this.notPlaced = value;
            return this;
        }

        /**
         * Sets refused.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder refused(final List<String> value) {
            this.refused = value;
            return this;
        }

        /**
         * Sets notes.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder notes(final List<String> value) {
            this.notes = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public Proposal build() {
            return new Proposal(
                    Objects.requireNonNull(this.repository, "repository"),
                    this.upstream,
                    Objects.requireNonNull(this.draft, "draft"),
                    Objects.requireNonNull(this.values, "values"),
                    Objects.requireNonNull(this.disagreements, "disagreements"),
                    Objects.requireNonNull(this.unplaced, "unplaced"),
                    Objects.requireNonNull(this.notPlaced, "notPlaced"),
                    Objects.requireNonNull(this.refused, "refused"),
                    Objects.requireNonNull(this.notes, "notes"));
        }
    }
}
