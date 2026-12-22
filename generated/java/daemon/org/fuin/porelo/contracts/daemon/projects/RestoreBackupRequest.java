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
 * The request of RestoreBackup.
 *
 * @param project Project NAME, as Projects.name gives it.
 * @param repository Which of the project's repositories to restore INTO. Default: the project's
 *     own. This writes over a mirror, and the pushes it destroys exist only there - so a bundle
 *     taken of one repository restored into another destroys the only copy of work that was never
 *     its. Pass the repository the bundle came from, as Backups was asked for it.
 * @param bundle Absolute path of the bundle, as Backups reports it.
 * @param dryRun Says what would happen and changes nothing.
 * @param force Proceeds although unreviewed work would be destroyed.
 */
public record RestoreBackupRequest(
        String project,
        @Nullable String repository,
        String bundle,
        @Nullable Boolean dryRun,
        @Nullable Boolean force)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<RestoreBackupRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String project = members_.required("project", Shapes.TEXT);
                        final String repository = members_.optional("repository", Shapes.TEXT);
                        final String bundle = members_.required("bundle", Shapes.TEXT);
                        final Boolean dryRun = members_.optional("dryRun", Shapes.TRUTH);
                        final Boolean force = members_.optional("force", Shapes.TRUTH);
                        if (!members_.sound() || project == null || bundle == null) {
                            return null;
                        }
                        return new RestoreBackupRequest(project, repository, bundle, dryRun, force);
                    });

    /** Refuses a missing member and copies the lists. */
    public RestoreBackupRequest {
        Objects.requireNonNull(project, "project");
        Objects.requireNonNull(bundle, "bundle");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<RestoreBackupRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("project", this.project);
        if (this.repository != null) {
            document.put("repository", this.repository);
        }
        document.put("bundle", this.bundle);
        if (this.dryRun != null) {
            document.put("dryRun", this.dryRun);
        }
        if (this.force != null) {
            document.put("force", this.force);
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
                .bundle(this.bundle)
                .dryRun(this.dryRun)
                .force(this.force);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "RestoreBackupRequest[project, repository, bundle, dryRun, force]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String project;
        private @Nullable String repository;
        private @Nullable String bundle;
        private @Nullable Boolean dryRun;
        private @Nullable Boolean force;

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
         * Sets force.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder force(final @Nullable Boolean value) {
            this.force = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public RestoreBackupRequest build() {
            return new RestoreBackupRequest(
                    Objects.requireNonNull(this.project, "project"),
                    this.repository,
                    Objects.requireNonNull(this.bundle, "bundle"),
                    this.dryRun,
                    this.force);
        }
    }
}
