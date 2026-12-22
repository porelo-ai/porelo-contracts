package org.fuin.porelo.contracts.daemon.common;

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
 * One source of a task, as its start recorded it.
 *
 * @param directory The member directory.
 * @param address "" in what a task itself is answered, as in its push: where a source lies is the
 *     person's alone.
 * @param branch The branch its changes go to.
 * @param pushChecked As SourceCheck.pushChecked was at the start.
 * @param push Its last release, kept in every state until the next one replaces it; absent before
 *     the first.
 * @param builds As Task.builds, buildReader, buildProblem and buildsCredential, for this source's
 *     branch. Followed in an online project alone.
 * @param buildReader The member buildReader.
 * @param buildProblem The member buildProblem.
 * @param buildsCredential A credential this machine lacks for something beside the agent: what it
 *     is for, what is needed, and what to run ON THAT MACHINE to make it. storeCommand reads
 *     nothing on standard input.
 */
public record TaskSource(
        String directory,
        String address,
        String branch,
        boolean pushChecked,
        @Nullable SourcePush push,
        List<Build> builds,
        String buildReader,
        String buildProblem,
        @Nullable MissingCredential buildsCredential)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<TaskSource> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String directory = members_.required("directory", Shapes.TEXT);
                        final String address = members_.required("address", Shapes.TEXT);
                        final String branch = members_.required("branch", Shapes.TEXT);
                        final Boolean pushChecked = members_.required("pushChecked", Shapes.TRUTH);
                        final SourcePush push = members_.optional("push", SourcePush.SHAPE);
                        final List<Build> builds =
                                members_.required("builds", Shapes.list(Build.SHAPE));
                        final String buildReader = members_.required("buildReader", Shapes.TEXT);
                        final String buildProblem = members_.required("buildProblem", Shapes.TEXT);
                        final MissingCredential buildsCredential =
                                members_.optional("buildsCredential", MissingCredential.SHAPE);
                        if (!members_.sound()
                                || directory == null
                                || address == null
                                || branch == null
                                || pushChecked == null
                                || builds == null
                                || buildReader == null
                                || buildProblem == null) {
                            return null;
                        }
                        return new TaskSource(
                                directory,
                                address,
                                branch,
                                pushChecked,
                                push,
                                builds,
                                buildReader,
                                buildProblem,
                                buildsCredential);
                    });

    /** Refuses a missing member and copies the lists. */
    public TaskSource {
        Objects.requireNonNull(directory, "directory");
        Objects.requireNonNull(address, "address");
        Objects.requireNonNull(branch, "branch");
        builds = List.copyOf(builds);
        Objects.requireNonNull(buildReader, "buildReader");
        Objects.requireNonNull(buildProblem, "buildProblem");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<TaskSource> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("directory", this.directory);
        document.put("address", this.address);
        document.put("branch", this.branch);
        document.put("pushChecked", this.pushChecked);
        if (this.push != null) {
            document.put("push", this.push.toDocument());
        }
        document.put("builds", Shapes.each(this.builds, each1 -> each1.toDocument()));
        document.put("buildReader", this.buildReader);
        document.put("buildProblem", this.buildProblem);
        if (this.buildsCredential != null) {
            document.put("buildsCredential", this.buildsCredential.toDocument());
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
                .branch(this.branch)
                .pushChecked(this.pushChecked)
                .push(this.push)
                .builds(this.builds)
                .buildReader(this.buildReader)
                .buildProblem(this.buildProblem)
                .buildsCredential(this.buildsCredential);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "TaskSource[directory, address, branch, pushChecked, push, builds, buildReader,"
                   + " buildProblem, buildsCredential]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String directory;
        private @Nullable String address;
        private @Nullable String branch;
        private @Nullable Boolean pushChecked;
        private @Nullable SourcePush push;
        private @Nullable List<Build> builds;
        private @Nullable String buildReader;
        private @Nullable String buildProblem;
        private @Nullable MissingCredential buildsCredential;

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
         * @param value The value.
         * @return This builder.
         */
        public Builder address(final String value) {
            this.address = value;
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
         * Sets pushChecked.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder pushChecked(final boolean value) {
            this.pushChecked = value;
            return this;
        }

        /**
         * Sets push.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder push(final @Nullable SourcePush value) {
            this.push = value;
            return this;
        }

        /**
         * Sets builds.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder builds(final List<Build> value) {
            this.builds = value;
            return this;
        }

        /**
         * Sets buildReader.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder buildReader(final String value) {
            this.buildReader = value;
            return this;
        }

        /**
         * Sets buildProblem.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder buildProblem(final String value) {
            this.buildProblem = value;
            return this;
        }

        /**
         * Sets buildsCredential.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder buildsCredential(final @Nullable MissingCredential value) {
            this.buildsCredential = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public TaskSource build() {
            return new TaskSource(
                    Objects.requireNonNull(this.directory, "directory"),
                    Objects.requireNonNull(this.address, "address"),
                    Objects.requireNonNull(this.branch, "branch"),
                    Objects.requireNonNull(this.pushChecked, "pushChecked"),
                    this.push,
                    Objects.requireNonNull(this.builds, "builds"),
                    Objects.requireNonNull(this.buildReader, "buildReader"),
                    Objects.requireNonNull(this.buildProblem, "buildProblem"),
                    this.buildsCredential);
        }
    }
}
