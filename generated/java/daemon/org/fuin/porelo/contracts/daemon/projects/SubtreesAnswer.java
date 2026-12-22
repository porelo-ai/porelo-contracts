package org.fuin.porelo.contracts.daemon.projects;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.fuin.porelo.contracts.daemon.common.Subtree;
import org.jspecify.annotations.Nullable;

/**
 * The answer of Subtrees.
 *
 * @param subtrees The member subtrees.
 * @param submodules The member submodules.
 * @param origin The member origin.
 * @param branch The member branch.
 */
public record SubtreesAnswer(
        List<Subtree> subtrees, List<String> submodules, String origin, String branch)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<SubtreesAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<Subtree> subtrees =
                                members_.required("subtrees", Shapes.list(Subtree.SHAPE));
                        final List<String> submodules =
                                members_.required("submodules", Shapes.list(Shapes.TEXT));
                        final String origin = members_.required("origin", Shapes.TEXT);
                        final String branch = members_.required("branch", Shapes.TEXT);
                        if (!members_.sound()
                                || subtrees == null
                                || submodules == null
                                || origin == null
                                || branch == null) {
                            return null;
                        }
                        return new SubtreesAnswer(subtrees, submodules, origin, branch);
                    });

    /** Refuses a missing member and copies the lists. */
    public SubtreesAnswer {
        subtrees = List.copyOf(subtrees);
        submodules = List.copyOf(submodules);
        Objects.requireNonNull(origin, "origin");
        Objects.requireNonNull(branch, "branch");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<SubtreesAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("subtrees", Shapes.each(this.subtrees, each1 -> each1.toDocument()));
        document.put("submodules", this.submodules);
        document.put("origin", this.origin);
        document.put("branch", this.branch);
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
                .subtrees(this.subtrees)
                .submodules(this.submodules)
                .origin(this.origin)
                .branch(this.branch);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "SubtreesAnswer[subtrees, submodules, origin, branch]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<Subtree> subtrees;
        private @Nullable List<String> submodules;
        private @Nullable String origin;
        private @Nullable String branch;

        private Builder() {}

        /**
         * Sets subtrees.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder subtrees(final List<Subtree> value) {
            this.subtrees = value;
            return this;
        }

        /**
         * Sets submodules.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder submodules(final List<String> value) {
            this.submodules = value;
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
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public SubtreesAnswer build() {
            return new SubtreesAnswer(
                    Objects.requireNonNull(this.subtrees, "subtrees"),
                    Objects.requireNonNull(this.submodules, "submodules"),
                    Objects.requireNonNull(this.origin, "origin"),
                    Objects.requireNonNull(this.branch, "branch"));
        }
    }
}
