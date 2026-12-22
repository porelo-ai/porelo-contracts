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
 * One repository a forge credential of the person reaches.
 *
 * @param instance As AdapterInstance.address spells it, and the adapter that read it.
 * @param adapter The member adapter.
 * @param fullName Owner and name, as the forge spells them.
 * @param https What ChosenSource.address takes; ssh absent where the forge gives none.
 * @param ssh The member ssh.
 * @param defaultBranch Absent where the forge says the repository is empty. One that is present
 *     need not exist: RepositoryBranches answering no branches is what shows an empty repository.
 * @param private_ The member private.
 * @param push Whether the credential may push there; absent where the forge did not say.
 */
public record ForgeRepository(
        String instance,
        String adapter,
        String fullName,
        String https,
        @Nullable String ssh,
        @Nullable String defaultBranch,
        boolean private_,
        @Nullable Boolean push)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<ForgeRepository> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String instance = members_.required("instance", Shapes.TEXT);
                        final String adapter = members_.required("adapter", Shapes.TEXT);
                        final String fullName = members_.required("fullName", Shapes.TEXT);
                        final String https = members_.required("https", Shapes.TEXT);
                        final String ssh = members_.optional("ssh", Shapes.TEXT);
                        final String defaultBranch =
                                members_.optional("defaultBranch", Shapes.TEXT);
                        final Boolean private_ = members_.required("private", Shapes.TRUTH);
                        final Boolean push = members_.optional("push", Shapes.TRUTH);
                        if (!members_.sound()
                                || instance == null
                                || adapter == null
                                || fullName == null
                                || https == null
                                || private_ == null) {
                            return null;
                        }
                        return new ForgeRepository(
                                instance,
                                adapter,
                                fullName,
                                https,
                                ssh,
                                defaultBranch,
                                private_,
                                push);
                    });

    /** Refuses a missing member and copies the lists. */
    public ForgeRepository {
        Objects.requireNonNull(instance, "instance");
        Objects.requireNonNull(adapter, "adapter");
        Objects.requireNonNull(fullName, "fullName");
        Objects.requireNonNull(https, "https");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ForgeRepository> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("instance", this.instance);
        document.put("adapter", this.adapter);
        document.put("fullName", this.fullName);
        document.put("https", this.https);
        if (this.ssh != null) {
            document.put("ssh", this.ssh);
        }
        if (this.defaultBranch != null) {
            document.put("defaultBranch", this.defaultBranch);
        }
        document.put("private", this.private_);
        if (this.push != null) {
            document.put("push", this.push);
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
                .instance(this.instance)
                .adapter(this.adapter)
                .fullName(this.fullName)
                .https(this.https)
                .ssh(this.ssh)
                .defaultBranch(this.defaultBranch)
                .private_(this.private_)
                .push(this.push);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ForgeRepository[instance, adapter, fullName, https, ssh, defaultBranch, private_,"
                   + " push]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String instance;
        private @Nullable String adapter;
        private @Nullable String fullName;
        private @Nullable String https;
        private @Nullable String ssh;
        private @Nullable String defaultBranch;
        private @Nullable Boolean private_;
        private @Nullable Boolean push;

        private Builder() {}

        /**
         * Sets instance.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder instance(final String value) {
            this.instance = value;
            return this;
        }

        /**
         * Sets adapter.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder adapter(final String value) {
            this.adapter = value;
            return this;
        }

        /**
         * Sets fullName.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder fullName(final String value) {
            this.fullName = value;
            return this;
        }

        /**
         * Sets https.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder https(final String value) {
            this.https = value;
            return this;
        }

        /**
         * Sets ssh.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder ssh(final @Nullable String value) {
            this.ssh = value;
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
         * Sets private_.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder private_(final boolean value) {
            this.private_ = value;
            return this;
        }

        /**
         * Sets push.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder push(final @Nullable Boolean value) {
            this.push = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ForgeRepository build() {
            return new ForgeRepository(
                    Objects.requireNonNull(this.instance, "instance"),
                    Objects.requireNonNull(this.adapter, "adapter"),
                    Objects.requireNonNull(this.fullName, "fullName"),
                    Objects.requireNonNull(this.https, "https"),
                    this.ssh,
                    this.defaultBranch,
                    Objects.requireNonNull(this.private_, "private"),
                    this.push);
        }
    }
}
