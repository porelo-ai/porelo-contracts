package org.fuin.porelo.contracts.adapter.adapter;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.adapter.common.Git;
import org.fuin.porelo.contracts.adapter.common.Service;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * adapter is the adapter's name, as its executable is found; git is absent for an adapter whose
 * instances host no git. The forge facts are optional and static; an adapter leaving one out
 * declares nothing for it.
 *
 * @param adapter The adapter's name, as its executable is found.
 * @param services The member services.
 * @param git Absent for an adapter whose instances host no git.
 * @param ciPaths Where a repository holds CI definitions; an entry ending in "/" is a directory
 *     from the repository's root, any other entry a file name matched in every directory.
 * @param apiAliases Web hosts whose API another host answers.
 * @param revocationHints Where a person revokes an authorized token.
 * @param keySettingsPage The path below the forge's address where a person adds an SSH key
 *     ("user/settings/keys").
 * @param knownHosts Hosts Porelo labels as this forge's in its egress report.
 */
public record DescribeAnswer(
        String adapter,
        List<Service> services,
        @Nullable Git git,
        @Nullable List<String> ciPaths,
        @Nullable List<ApiAlias> apiAliases,
        @Nullable RevocationHints revocationHints,
        @Nullable String keySettingsPage,
        @Nullable List<KnownHost> knownHosts)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<DescribeAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String adapter = members_.required("adapter", Shapes.TEXT);
                        final List<Service> services =
                                members_.required("services", Shapes.list(Service.SHAPE));
                        final Git git = members_.optional("git", Git.SHAPE);
                        final List<String> ciPaths =
                                members_.optional("ciPaths", Shapes.list(Shapes.TEXT));
                        final List<ApiAlias> apiAliases =
                                members_.optional("apiAliases", Shapes.list(ApiAlias.SHAPE));
                        final RevocationHints revocationHints =
                                members_.optional("revocationHints", RevocationHints.SHAPE);
                        final String keySettingsPage =
                                members_.optional("keySettingsPage", Shapes.TEXT);
                        final List<KnownHost> knownHosts =
                                members_.optional("knownHosts", Shapes.list(KnownHost.SHAPE));
                        if (!members_.sound() || adapter == null || services == null) {
                            return null;
                        }
                        return new DescribeAnswer(
                                adapter,
                                services,
                                git,
                                ciPaths,
                                apiAliases,
                                revocationHints,
                                keySettingsPage,
                                knownHosts);
                    });

    /** Refuses a missing member and copies the lists. */
    public DescribeAnswer {
        Objects.requireNonNull(adapter, "adapter");
        services = List.copyOf(services);
        ciPaths = ciPaths == null ? null : List.copyOf(ciPaths);
        apiAliases = apiAliases == null ? null : List.copyOf(apiAliases);
        knownHosts = knownHosts == null ? null : List.copyOf(knownHosts);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<DescribeAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("adapter", this.adapter);
        document.put("services", Shapes.each(this.services, each1 -> each1.toDocument()));
        if (this.git != null) {
            document.put("git", this.git.toDocument());
        }
        if (this.ciPaths != null) {
            document.put("ciPaths", this.ciPaths);
        }
        if (this.apiAliases != null) {
            document.put("apiAliases", Shapes.each(this.apiAliases, each1 -> each1.toDocument()));
        }
        if (this.revocationHints != null) {
            document.put("revocationHints", this.revocationHints.toDocument());
        }
        if (this.keySettingsPage != null) {
            document.put("keySettingsPage", this.keySettingsPage);
        }
        if (this.knownHosts != null) {
            document.put("knownHosts", Shapes.each(this.knownHosts, each1 -> each1.toDocument()));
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
                .adapter(this.adapter)
                .services(this.services)
                .git(this.git)
                .ciPaths(this.ciPaths)
                .apiAliases(this.apiAliases)
                .revocationHints(this.revocationHints)
                .keySettingsPage(this.keySettingsPage)
                .knownHosts(this.knownHosts);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "DescribeAnswer[adapter, services, git, ciPaths, apiAliases, revocationHints,"
                   + " keySettingsPage, knownHosts]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String adapter;
        private @Nullable List<Service> services;
        private @Nullable Git git;
        private @Nullable List<String> ciPaths;
        private @Nullable List<ApiAlias> apiAliases;
        private @Nullable RevocationHints revocationHints;
        private @Nullable String keySettingsPage;
        private @Nullable List<KnownHost> knownHosts;

        private Builder() {}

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
         * Sets services.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder services(final List<Service> value) {
            this.services = value;
            return this;
        }

        /**
         * Sets git.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder git(final @Nullable Git value) {
            this.git = value;
            return this;
        }

        /**
         * Sets ciPaths.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder ciPaths(final @Nullable List<String> value) {
            this.ciPaths = value;
            return this;
        }

        /**
         * Sets apiAliases.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder apiAliases(final @Nullable List<ApiAlias> value) {
            this.apiAliases = value;
            return this;
        }

        /**
         * Sets revocationHints.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder revocationHints(final @Nullable RevocationHints value) {
            this.revocationHints = value;
            return this;
        }

        /**
         * Sets keySettingsPage.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder keySettingsPage(final @Nullable String value) {
            this.keySettingsPage = value;
            return this;
        }

        /**
         * Sets knownHosts.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder knownHosts(final @Nullable List<KnownHost> value) {
            this.knownHosts = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public DescribeAnswer build() {
            return new DescribeAnswer(
                    Objects.requireNonNull(this.adapter, "adapter"),
                    Objects.requireNonNull(this.services, "services"),
                    this.git,
                    this.ciPaths,
                    this.apiAliases,
                    this.revocationHints,
                    this.keySettingsPage,
                    this.knownHosts);
        }
    }
}
