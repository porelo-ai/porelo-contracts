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
 * Where a task's work goes: at once for an online task, once approved for a guarded one.
 *
 * @param kind What kind of place approved work goes to. It alone decides what a screen says, never
 *     the form of the address; an unknown one is shown by its address. One of `CHECKOUT`, `FORGE`,
 *     `SOURCES`. - `CHECKOUT`: The work of a guarded task of 'default' started in a checkout on
 *     this machine, one Porelo made at an earlier start included, goes back into that checkout, its
 *     subtrees' directories with it. Nothing leaves the machine; the person pushes on. - `FORGE`:
 *     The work of an online task, or of a guarded one started without a checkout, goes to the
 *     central forge; on a host with its own forge an approval brings it to that forge first, and
 *     PushToCentral on to the central one. A start that names a project other than 'default' is one
 *     of these, also when it is made in a checkout. - `SOURCES`: The work of a guarded task whose
 *     start made its checkout from several addresses goes to each of them, for its directory.
 * @param address With CHECKOUT the checkout's top folder on the daemon's machine, with FORGE the
 *     central forge's address without a credential, with SOURCES "": each address stands in
 *     CanStart's sources before the start and in the task's own (Task.sources) after it.
 * @param branch The branch the work goes to when none is named. With CHECKOUT the branch named at
 *     the start, else porelo/&lt;task&gt;, at a pull request too. With FORGE the branch of the pull
 *     request the task works at or goes on in, else the branch recorded for the task, else
 *     porelo/&lt;task&gt;. "" with SOURCES, and where Approve would answer BranchRequired or
 *     BranchRefused.
 * @param pullRequest The pull request the task was placed at with the right push, with CHECKOUT and
 *     FORGE alike; absent otherwise. With CHECKOUT it says where the person pushes the approved
 *     branch to.
 */
public record WorkTarget(
        String kind, String address, String branch, @Nullable WorkPullRequest pullRequest)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<WorkTarget> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String kind = members_.required("kind", Shapes.TEXT);
                        final String address = members_.required("address", Shapes.TEXT);
                        final String branch = members_.required("branch", Shapes.TEXT);
                        final WorkPullRequest pullRequest =
                                members_.optional("pullRequest", WorkPullRequest.SHAPE);
                        if (!members_.sound()
                                || kind == null
                                || address == null
                                || branch == null) {
                            return null;
                        }
                        return new WorkTarget(kind, address, branch, pullRequest);
                    });

    /** Refuses a missing member and copies the lists. */
    public WorkTarget {
        Objects.requireNonNull(kind, "kind");
        Objects.requireNonNull(address, "address");
        Objects.requireNonNull(branch, "branch");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<WorkTarget> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("kind", this.kind);
        document.put("address", this.address);
        document.put("branch", this.branch);
        if (this.pullRequest != null) {
            document.put("pullRequest", this.pullRequest.toDocument());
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
                .kind(this.kind)
                .address(this.address)
                .branch(this.branch)
                .pullRequest(this.pullRequest);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "WorkTarget[kind, address, branch, pullRequest]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String kind;
        private @Nullable String address;
        private @Nullable String branch;
        private @Nullable WorkPullRequest pullRequest;

        private Builder() {}

        /**
         * Sets kind.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder kind(final String value) {
            this.kind = value;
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
         * Sets pullRequest.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder pullRequest(final @Nullable WorkPullRequest value) {
            this.pullRequest = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public WorkTarget build() {
            return new WorkTarget(
                    Objects.requireNonNull(this.kind, "kind"),
                    Objects.requireNonNull(this.address, "address"),
                    Objects.requireNonNull(this.branch, "branch"),
                    this.pullRequest);
        }
    }
}
