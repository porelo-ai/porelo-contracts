package org.fuin.porelo.contracts.daemon.egress;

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
 * The request of SetEgress.
 *
 * @param project Project NAME, as Projects.name gives it.
 * @param repository Which of the project's repositories the change is asked for. Default: the
 *     project's own. What a task may reach is the project's alone, so the section is the project's
 *     egress whichever repository is named; one the file does not name is refused.
 * @param addSets Curated sets to declare. A set this machine does not have is refused.
 * @param removeSets The member removeSets.
 * @param addDomains Hosts to declare directly, for a mirror no set covers.
 * @param removeDomains The member removeDomains.
 * @param dryRun Answer PREVIEWED with entry rather than refusing; nothing is written either way.
 */
public record SetEgressRequest(
        String project,
        @Nullable String repository,
        @Nullable List<String> addSets,
        @Nullable List<String> removeSets,
        @Nullable List<String> addDomains,
        @Nullable List<String> removeDomains,
        @Nullable Boolean dryRun)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<SetEgressRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String project = members_.required("project", Shapes.TEXT);
                        final String repository = members_.optional("repository", Shapes.TEXT);
                        final List<String> addSets =
                                members_.optional("addSets", Shapes.list(Shapes.TEXT));
                        final List<String> removeSets =
                                members_.optional("removeSets", Shapes.list(Shapes.TEXT));
                        final List<String> addDomains =
                                members_.optional("addDomains", Shapes.list(Shapes.TEXT));
                        final List<String> removeDomains =
                                members_.optional("removeDomains", Shapes.list(Shapes.TEXT));
                        final Boolean dryRun = members_.optional("dryRun", Shapes.TRUTH);
                        if (!members_.sound() || project == null) {
                            return null;
                        }
                        return new SetEgressRequest(
                                project,
                                repository,
                                addSets,
                                removeSets,
                                addDomains,
                                removeDomains,
                                dryRun);
                    });

    /** Refuses a missing member and copies the lists. */
    public SetEgressRequest {
        Objects.requireNonNull(project, "project");
        addSets = addSets == null ? null : List.copyOf(addSets);
        removeSets = removeSets == null ? null : List.copyOf(removeSets);
        addDomains = addDomains == null ? null : List.copyOf(addDomains);
        removeDomains = removeDomains == null ? null : List.copyOf(removeDomains);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<SetEgressRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("project", this.project);
        if (this.repository != null) {
            document.put("repository", this.repository);
        }
        if (this.addSets != null) {
            document.put("addSets", this.addSets);
        }
        if (this.removeSets != null) {
            document.put("removeSets", this.removeSets);
        }
        if (this.addDomains != null) {
            document.put("addDomains", this.addDomains);
        }
        if (this.removeDomains != null) {
            document.put("removeDomains", this.removeDomains);
        }
        if (this.dryRun != null) {
            document.put("dryRun", this.dryRun);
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
                .repository(this.repository)
                .addSets(this.addSets)
                .removeSets(this.removeSets)
                .addDomains(this.addDomains)
                .removeDomains(this.removeDomains)
                .dryRun(this.dryRun);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "SetEgressRequest[project, repository, addSets, removeSets, addDomains,"
                   + " removeDomains, dryRun]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String project;
        private @Nullable String repository;
        private @Nullable List<String> addSets;
        private @Nullable List<String> removeSets;
        private @Nullable List<String> addDomains;
        private @Nullable List<String> removeDomains;
        private @Nullable Boolean dryRun;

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
         * Sets addSets.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder addSets(final @Nullable List<String> value) {
            this.addSets = value;
            return this;
        }

        /**
         * Sets removeSets.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder removeSets(final @Nullable List<String> value) {
            this.removeSets = value;
            return this;
        }

        /**
         * Sets addDomains.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder addDomains(final @Nullable List<String> value) {
            this.addDomains = value;
            return this;
        }

        /**
         * Sets removeDomains.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder removeDomains(final @Nullable List<String> value) {
            this.removeDomains = value;
            return this;
        }

        /**
         * Sets dryRun.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder dryRun(final @Nullable Boolean value) {
            this.dryRun = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public SetEgressRequest build() {
            return new SetEgressRequest(
                    Objects.requireNonNull(this.project, "project"),
                    this.repository,
                    this.addSets,
                    this.removeSets,
                    this.addDomains,
                    this.removeDomains,
                    this.dryRun);
        }
    }
}
