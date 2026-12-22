package org.fuin.porelo.contracts.daemon.common;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * A subtree of a checkout, as its history and this machine say.
 *
 * @param directory Its prefix in the checkout, of one path component or several (vendor/lib).
 * @param address Where it comes from. Absent while no remote of the checkout holds its split commit
 *     and nothing is kept for it on this machine.
 * @param addressFrom How the address was found: remote (a remote of the checkout holds the split
 *     commit), kept (KeepSubtreeSource), project (project.yml names it) or made (this machine made
 *     the checkout). Absent with address. Found by remote or project it is a suggestion: a start
 *     uses it only once the person keeps it with KeepSubtreeSource.
 * @param remote The remote, with addressFrom remote.
 * @param branch The branch it is pulled from, as kept, made, or the remote's branch that holds the
 *     split commit. Absent when none is known.
 * @param split The source's commit it was last added or pulled at (git-subtree-split).
 * @param squashed Whether it was added and pulled with --squash. A false one refuses a start, since
 *     its whole history would reach the task.
 * @param moved Whether the source's branch moved past split, as its address answered. Absent where
 *     it was not asked, as an address only suggested, or could not be; movedWhy then says why.
 * @param movedWhy The member movedWhy.
 * @param build The build source kept for it. Absent where none is kept; the project's builds then
 *     serve it where they read its address.
 */
public record Subtree(
        String directory,
        @Nullable String address,
        @Nullable String addressFrom,
        @Nullable String remote,
        @Nullable String branch,
        String split,
        boolean squashed,
        @Nullable Boolean moved,
        @Nullable String movedWhy,
        @Nullable SourceBuild build)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<Subtree> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String directory = members_.required("directory", Shapes.TEXT);
                        final String address = members_.optional("address", Shapes.TEXT);
                        final String addressFrom = members_.optional("addressFrom", Shapes.TEXT);
                        final String remote = members_.optional("remote", Shapes.TEXT);
                        final String branch = members_.optional("branch", Shapes.TEXT);
                        final String split = members_.required("split", Shapes.TEXT);
                        final Boolean squashed = members_.required("squashed", Shapes.TRUTH);
                        final Boolean moved = members_.optional("moved", Shapes.TRUTH);
                        final String movedWhy = members_.optional("movedWhy", Shapes.TEXT);
                        final SourceBuild build = members_.optional("build", SourceBuild.SHAPE);
                        if (!members_.sound()
                                || directory == null
                                || split == null
                                || squashed == null) {
                            return null;
                        }
                        return new Subtree(
                                directory,
                                address,
                                addressFrom,
                                remote,
                                branch,
                                split,
                                squashed,
                                moved,
                                movedWhy,
                                build);
                    });

    /** Refuses a missing member and copies the lists. */
    public Subtree {
        Objects.requireNonNull(directory, "directory");
        Objects.requireNonNull(split, "split");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<Subtree> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("directory", this.directory);
        if (this.address != null) {
            document.put("address", this.address);
        }
        if (this.addressFrom != null) {
            document.put("addressFrom", this.addressFrom);
        }
        if (this.remote != null) {
            document.put("remote", this.remote);
        }
        if (this.branch != null) {
            document.put("branch", this.branch);
        }
        document.put("split", this.split);
        document.put("squashed", this.squashed);
        if (this.moved != null) {
            document.put("moved", this.moved);
        }
        if (this.movedWhy != null) {
            document.put("movedWhy", this.movedWhy);
        }
        if (this.build != null) {
            document.put("build", this.build.toDocument());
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
                .directory(this.directory)
                .address(this.address)
                .addressFrom(this.addressFrom)
                .remote(this.remote)
                .branch(this.branch)
                .split(this.split)
                .squashed(this.squashed)
                .moved(this.moved)
                .movedWhy(this.movedWhy)
                .build(this.build);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "Subtree[directory, address, addressFrom, remote, branch, split, squashed, moved,"
                   + " movedWhy, build]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String directory;
        private @Nullable String address;
        private @Nullable String addressFrom;
        private @Nullable String remote;
        private @Nullable String branch;
        private @Nullable String split;
        private @Nullable Boolean squashed;
        private @Nullable Boolean moved;
        private @Nullable String movedWhy;
        private @Nullable SourceBuild build;

        private Builder() {}

        /**
         * Sets directory.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder directory(final String value) {
            this.directory = value;
            return this;
        }

        /**
         * Sets address.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder address(final @Nullable String value) {
            this.address = value;
            return this;
        }

        /**
         * Sets addressFrom.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder addressFrom(final @Nullable String value) {
            this.addressFrom = value;
            return this;
        }

        /**
         * Sets remote.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder remote(final @Nullable String value) {
            this.remote = value;
            return this;
        }

        /**
         * Sets branch.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder branch(final @Nullable String value) {
            this.branch = value;
            return this;
        }

        /**
         * Sets split.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder split(final String value) {
            this.split = value;
            return this;
        }

        /**
         * Sets squashed.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder squashed(final boolean value) {
            this.squashed = value;
            return this;
        }

        /**
         * Sets moved.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder moved(final @Nullable Boolean value) {
            this.moved = value;
            return this;
        }

        /**
         * Sets movedWhy.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder movedWhy(final @Nullable String value) {
            this.movedWhy = value;
            return this;
        }

        /**
         * Sets build.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder build(final @Nullable SourceBuild value) {
            this.build = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public Subtree build() {
            return new Subtree(
                    Objects.requireNonNull(this.directory, "directory"),
                    this.address,
                    this.addressFrom,
                    this.remote,
                    this.branch,
                    Objects.requireNonNull(this.split, "split"),
                    Objects.requireNonNull(this.squashed, "squashed"),
                    this.moved,
                    this.movedWhy,
                    this.build);
        }
    }
}
