package org.fuin.porelo.contracts.daemon.gate;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The request of SignedMergePrepare.
 *
 * @param project The project the work belongs to, by the name the person's computer knows it by.
 * @param name The push's name, as PendingBundle took it.
 * @param commit The full commit the person reviewed, as Review.commit answers it. The bundle must
 *     hold exactly it as its head, otherwise MovedSinceReview.
 * @param bundle The bundle, base64, as PendingBundle of the machine that holds the work answered
 *     it. One that cannot be read, or that rests on a commit the repository does not hold, is
 *     refused as InvalidParameter naming bundle.
 * @param address The https address of the repository the merge goes to, without a user, query or
 *     fragment; any other form is refused as InvalidParameter before anything is asked.
 * @param branch The branch to merge onto, by its name as git takes one, never a refspec, otherwise
 *     InvalidParameter. Absent: the repository's default branch. One the repository does not have
 *     is refused as UpstreamUnreadable NOT_FOUND.
 */
public record SignedMergePrepareRequest(
        String project,
        String name,
        String commit,
        String bundle,
        String address,
        @Nullable String branch)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<SignedMergePrepareRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String project = members_.required("project", Shapes.TEXT);
                        final String name = members_.required("name", Shapes.TEXT);
                        final String commit = members_.required("commit", Shapes.TEXT);
                        final String bundle = members_.required("bundle", Shapes.TEXT);
                        final String address = members_.required("address", Shapes.TEXT);
                        final String branch = members_.optional("branch", Shapes.TEXT);
                        if (!members_.sound()
                                || project == null
                                || name == null
                                || commit == null
                                || bundle == null
                                || address == null) {
                            return null;
                        }
                        return new SignedMergePrepareRequest(
                                project, name, commit, bundle, address, branch);
                    });

    /** Refuses a missing member and copies the lists. */
    public SignedMergePrepareRequest {
        Objects.requireNonNull(project, "project");
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(commit, "commit");
        Objects.requireNonNull(bundle, "bundle");
        Objects.requireNonNull(address, "address");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<SignedMergePrepareRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("project", this.project);
        document.put("name", this.name);
        document.put("commit", this.commit);
        document.put("bundle", this.bundle);
        document.put("address", this.address);
        if (this.branch != null) {
            document.put("branch", this.branch);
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
                .project(this.project)
                .name(this.name)
                .commit(this.commit)
                .bundle(this.bundle)
                .address(this.address)
                .branch(this.branch);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "SignedMergePrepareRequest[project, name, commit, bundle, address, branch]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String project;
        private @Nullable String name;
        private @Nullable String commit;
        private @Nullable String bundle;
        private @Nullable String address;
        private @Nullable String branch;

        private Builder() {}

        /**
         * Sets project.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder project(final String value) {
            this.project = value;
            return this;
        }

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
         * Sets commit.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder commit(final String value) {
            this.commit = value;
            return this;
        }

        /**
         * Sets bundle.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder bundle(final String value) {
            this.bundle = value;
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
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder branch(final @Nullable String value) {
            this.branch = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public SignedMergePrepareRequest build() {
            return new SignedMergePrepareRequest(
                    Objects.requireNonNull(this.project, "project"),
                    Objects.requireNonNull(this.name, "name"),
                    Objects.requireNonNull(this.commit, "commit"),
                    Objects.requireNonNull(this.bundle, "bundle"),
                    Objects.requireNonNull(this.address, "address"),
                    this.branch);
        }
    }
}
