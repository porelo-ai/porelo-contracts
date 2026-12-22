package org.fuin.porelo.contracts.daemon.taskcontrol;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.fuin.porelo.contracts.daemon.common.HostKey;
import org.fuin.porelo.contracts.daemon.common.MissingCredential;
import org.jspecify.annotations.Nullable;

/**
 * What CanStart found of one source.
 *
 * @param directory As it would be in the checkout; with DIRECTORY_TAKEN more than one check names
 *     the same.
 * @param address The member address.
 * @param branch The member branch.
 * @param outcome Whether one source can take part in a start. New values may appear; show an
 *     unknown one by SourceCheck.detail. One of `READY`, `UNKNOWN_HOST_KEY`. - `SUBMODULE`: A
 *     submodule, in a checkout that also holds subtrees or in a chosen repository: the gate would
 *     get only the pointer, neither its commit nor its files. In a checkout it has a check of its
 *     own, with its path as directory. - `NOT_SQUASHED`: The subtree was added or pulled without
 *     --squash. - `ADDRESS_UNKNOWN`: No address is known for it: KeepSubtreeSource first. -
 *     `ADDRESS_UNCONFIRMED`: address is only suggested, by a remote of the checkout or by
 *     project.yml: KeepSubtreeSource with it, once for this checkout and directory. The lines that
 *     make a directory a subtree are text any commit can carry, so nothing is pushed to an address
 *     the person has not confirmed. - `PUSH_REFUSED`: The forge refuses the person's credential the
 *     task's branch. - `BRANCH_TAKEN`: The source already holds the task's branch. -
 *     `UNKNOWN_BRANCH`: The named branch is not at the address. - `DIRECTORY_TAKEN`: Two sources
 *     would share one directory. - `NOT_ALLOWED`: The address, directory or branch is not one
 *     Porelo takes, two sources have one address or one has the checkout's own, so that their
 *     branches would meet, or one's directory lies in another's; detail says which. -
 *     `NOT_ON_BASE`: The subtree's commit is not on the branch the task starts from. -
 *     `UNREADABLE`: The address cannot be read; detail says why. - `CREDENTIAL_MISSING`: No
 *     credential of the person's serves git at its instance; missing names it.
 * @param pushChecked With READY: whether the source was asked if it takes the task's branch. false
 *     where it could not be (a plain git remote, a local path): the start goes on, a client warns,
 *     and a refusal shows at the release. Absent otherwise.
 * @param detail For a person, always set, never a secret.
 * @param missing With CREDENTIAL_MISSING.
 * @param host With UNKNOWN_HOST_KEY: the host as TrustHostKey wants it, and what it offers now.
 * @param hostKeys The member hostKeys.
 */
public record SourceCheck(
        String directory,
        @Nullable String address,
        @Nullable String branch,
        String outcome,
        @Nullable Boolean pushChecked,
        String detail,
        @Nullable MissingCredential missing,
        @Nullable String host,
        @Nullable List<HostKey> hostKeys)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<SourceCheck> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String directory = members_.required("directory", Shapes.TEXT);
                        final String address = members_.optional("address", Shapes.TEXT);
                        final String branch = members_.optional("branch", Shapes.TEXT);
                        final String outcome = members_.required("outcome", Shapes.TEXT);
                        final Boolean pushChecked = members_.optional("pushChecked", Shapes.TRUTH);
                        final String detail = members_.required("detail", Shapes.TEXT);
                        final MissingCredential missing =
                                members_.optional("missing", MissingCredential.SHAPE);
                        final String host = members_.optional("host", Shapes.TEXT);
                        final List<HostKey> hostKeys =
                                members_.optional("hostKeys", Shapes.list(HostKey.SHAPE));
                        if (!members_.sound()
                                || directory == null
                                || outcome == null
                                || detail == null) {
                            return null;
                        }
                        return new SourceCheck(
                                directory,
                                address,
                                branch,
                                outcome,
                                pushChecked,
                                detail,
                                missing,
                                host,
                                hostKeys);
                    });

    /** Refuses a missing member and copies the lists. */
    public SourceCheck {
        Objects.requireNonNull(directory, "directory");
        Objects.requireNonNull(outcome, "outcome");
        Objects.requireNonNull(detail, "detail");
        hostKeys = hostKeys == null ? null : List.copyOf(hostKeys);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<SourceCheck> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("directory", this.directory);
        if (this.address != null) {
            document.put("address", this.address);
        }
        if (this.branch != null) {
            document.put("branch", this.branch);
        }
        document.put("outcome", this.outcome);
        if (this.pushChecked != null) {
            document.put("pushChecked", this.pushChecked);
        }
        document.put("detail", this.detail);
        if (this.missing != null) {
            document.put("missing", this.missing.toDocument());
        }
        if (this.host != null) {
            document.put("host", this.host);
        }
        if (this.hostKeys != null) {
            document.put("hostKeys", Shapes.each(this.hostKeys, each1 -> each1.toDocument()));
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
                .outcome(this.outcome)
                .pushChecked(this.pushChecked)
                .detail(this.detail)
                .missing(this.missing)
                .host(this.host)
                .hostKeys(this.hostKeys);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "SourceCheck[directory, address, branch, outcome, pushChecked, detail, missing,"
                   + " host, hostKeys]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String directory;
        private @Nullable String address;
        private @Nullable String branch;
        private @Nullable String outcome;
        private @Nullable Boolean pushChecked;
        private @Nullable String detail;
        private @Nullable MissingCredential missing;
        private @Nullable String host;
        private @Nullable List<HostKey> hostKeys;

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
         * Sets outcome.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder outcome(final String value) {
            this.outcome = value;
            return this;
        }

        /**
         * Sets pushChecked.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder pushChecked(final @Nullable Boolean value) {
            this.pushChecked = value;
            return this;
        }

        /**
         * Sets detail.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder detail(final String value) {
            this.detail = value;
            return this;
        }

        /**
         * Sets missing.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder missing(final @Nullable MissingCredential value) {
            this.missing = value;
            return this;
        }

        /**
         * Sets host.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder host(final @Nullable String value) {
            this.host = value;
            return this;
        }

        /**
         * Sets hostKeys.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder hostKeys(final @Nullable List<HostKey> value) {
            this.hostKeys = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public SourceCheck build() {
            return new SourceCheck(
                    Objects.requireNonNull(this.directory, "directory"),
                    this.address,
                    this.branch,
                    Objects.requireNonNull(this.outcome, "outcome"),
                    this.pushChecked,
                    Objects.requireNonNull(this.detail, "detail"),
                    this.missing,
                    this.host,
                    this.hostKeys);
        }
    }
}
