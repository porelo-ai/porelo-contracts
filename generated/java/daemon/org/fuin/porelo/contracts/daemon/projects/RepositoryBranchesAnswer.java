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
 * The answer of RepositoryBranches.
 *
 * @param branches The member branches.
 * @param defaultBranch The member defaultBranch.
 * @param reading The member reading.
 * @param paged How much of an answer there is when its reply holds only the first rows.
 */
public record RepositoryBranchesAnswer(
        List<BranchRow> branches,
        @Nullable String defaultBranch,
        String reading,
        @Nullable ForgePaged paged)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<RepositoryBranchesAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<BranchRow> branches =
                                members_.required("branches", Shapes.list(BranchRow.SHAPE));
                        final String defaultBranch =
                                members_.optional("defaultBranch", Shapes.TEXT);
                        final String reading = members_.required("reading", Shapes.TEXT);
                        final ForgePaged paged = members_.optional("paged", ForgePaged.SHAPE);
                        if (!members_.sound() || branches == null || reading == null) {
                            return null;
                        }
                        return new RepositoryBranchesAnswer(
                                branches, defaultBranch, reading, paged);
                    });

    /** Refuses a missing member and copies the lists. */
    public RepositoryBranchesAnswer {
        branches = List.copyOf(branches);
        Objects.requireNonNull(reading, "reading");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<RepositoryBranchesAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("branches", Shapes.each(this.branches, each1 -> each1.toDocument()));
        if (this.defaultBranch != null) {
            document.put("defaultBranch", this.defaultBranch);
        }
        document.put("reading", this.reading);
        if (this.paged != null) {
            document.put("paged", this.paged.toDocument());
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
        return new Builder()
                .branches(this.branches)
                .defaultBranch(this.defaultBranch)
                .reading(this.reading)
                .paged(this.paged);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "RepositoryBranchesAnswer[branches, defaultBranch, reading, paged]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<BranchRow> branches;
        private @Nullable String defaultBranch;
        private @Nullable String reading;
        private @Nullable ForgePaged paged;

        private Builder() {}

        /**
         * Sets branches.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder branches(final List<BranchRow> value) {
            this.branches = value;
            return this;
        }

        /**
         * Sets defaultBranch.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder defaultBranch(final @Nullable String value) {
            this.defaultBranch = value;
            return this;
        }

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
         * Sets paged.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder paged(final @Nullable ForgePaged value) {
            this.paged = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public RepositoryBranchesAnswer build() {
            return new RepositoryBranchesAnswer(
                    Objects.requireNonNull(this.branches, "branches"),
                    this.defaultBranch,
                    Objects.requireNonNull(this.reading, "reading"),
                    this.paged);
        }
    }
}
