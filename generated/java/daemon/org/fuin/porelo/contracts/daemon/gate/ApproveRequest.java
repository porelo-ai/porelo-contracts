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
 * The request of Approve.
 *
 * @param project The member project.
 * @param upstream An address to bring the work to instead of its target (PendingPush.target).
 *     Absent: the target.
 * @param repository Which repository of the project. Default: the project's own.
 * @param name The member name.
 * @param branch The branch the work goes to. Omitted or empty means the target's
 *     (PendingPush.target); BranchRequired when it has none because no branch is known. In a
 *     project with a branch block the task's must be recorded, and a named one must match its
 *     branch.pattern, or the answer is BranchRefused.
 * @param signed Merge the work onto the branch as a commit signed with the signing key the daemon's
 *     user has configured in git (user.signingkey; gpg.format ssh for an ssh key), and push that,
 *     rather than pushing the work as it is. For what the project's configuration is made of - a
 *     machine's enrolment - which every machine accepts only signed with the project's key. The
 *     machine never holds the key; git signs. Refused as Failed when the merge cannot be made or
 *     comes out unsigned. From the daemon an ssh-agent is reached only if its socket is in the
 *     daemon's environment; 'porelo gate approve --signed' in a terminal always is. 'branch' and
 *     this are the checkout's own repository's alone: a source gets the branch its task's start
 *     recorded, as unsigned commits.
 * @param commit The full lowercase 40- or 64-digit commit the person reviewed, as Review.commit
 *     answers it. Optional on the wire for compatibility; omitted or blank is refused as
 *     CommitNotNamed. Refused as MovedSinceReview when the push has moved since, so what goes is
 *     what was read. A branch that holds work the commit did not grow from is never written over:
 *     refused as BranchMoved for a branch at the forge that existed before the task and for a pull
 *     request's, and as BranchExists for porelo/&lt;task&gt; and for a branch in a checkout. A
 *     lease replaces a head only when it is the last commit this gate forwarded for this task, and
 *     only on a branch Porelo made for it, the host's own forge included, or on the branch of the
 *     pull request the task works at or goes on in; never on any other branch that existed before.
 */
public record ApproveRequest(
        String project,
        @Nullable String upstream,
        @Nullable String repository,
        String name,
        @Nullable String branch,
        @Nullable Boolean signed,
        @Nullable String commit)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<ApproveRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String project = members_.required("project", Shapes.TEXT);
                        final String upstream = members_.optional("upstream", Shapes.TEXT);
                        final String repository = members_.optional("repository", Shapes.TEXT);
                        final String name = members_.required("name", Shapes.TEXT);
                        final String branch = members_.optional("branch", Shapes.TEXT);
                        final Boolean signed = members_.optional("signed", Shapes.TRUTH);
                        final String commit = members_.optional("commit", Shapes.TEXT);
                        if (!members_.sound() || project == null || name == null) {
                            return null;
                        }
                        return new ApproveRequest(
                                project, upstream, repository, name, branch, signed, commit);
                    });

    /** Refuses a missing member and copies the lists. */
    public ApproveRequest {
        Objects.requireNonNull(project, "project");
        Objects.requireNonNull(name, "name");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ApproveRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("project", this.project);
        if (this.upstream != null) {
            document.put("upstream", this.upstream);
        }
        if (this.repository != null) {
            document.put("repository", this.repository);
        }
        document.put("name", this.name);
        if (this.branch != null) {
            document.put("branch", this.branch);
        }
        if (this.signed != null) {
            document.put("signed", this.signed);
        }
        if (this.commit != null) {
            document.put("commit", this.commit);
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
                .upstream(this.upstream)
                .repository(this.repository)
                .name(this.name)
                .branch(this.branch)
                .signed(this.signed)
                .commit(this.commit);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ApproveRequest[project, upstream, repository, name, branch, signed, commit]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String project;
        private @Nullable String upstream;
        private @Nullable String repository;
        private @Nullable String name;
        private @Nullable String branch;
        private @Nullable Boolean signed;
        private @Nullable String commit;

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
         * Sets repository.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder repository(final @Nullable String value) {
            this.repository = value;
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
         * Sets signed.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder signed(final @Nullable Boolean value) {
            this.signed = value;
            return this;
        }

        /**
         * Sets commit.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder commit(final @Nullable String value) {
            this.commit = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ApproveRequest build() {
            return new ApproveRequest(
                    Objects.requireNonNull(this.project, "project"),
                    this.upstream,
                    this.repository,
                    Objects.requireNonNull(this.name, "name"),
                    this.branch,
                    this.signed,
                    this.commit);
        }
    }
}
