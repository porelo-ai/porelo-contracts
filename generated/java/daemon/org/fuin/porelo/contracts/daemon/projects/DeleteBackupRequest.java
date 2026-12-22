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
 * The request of DeleteBackup.
 *
 * @param project Project NAME, as Projects.name gives it.
 * @param bundle Absolute path, exactly as Backups reported it.
 * @param dryRun Reports what would go, having removed nothing.
 */
public record DeleteBackupRequest(String project, String bundle, @Nullable Boolean dryRun)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<DeleteBackupRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String project = members_.required("project", Shapes.TEXT);
                        final String bundle = members_.required("bundle", Shapes.TEXT);
                        final Boolean dryRun = members_.optional("dryRun", Shapes.TRUTH);
                        if (!members_.sound() || project == null || bundle == null) {
                            return null;
                        }
                        return new DeleteBackupRequest(project, bundle, dryRun);
                    });

    /** Refuses a missing member and copies the lists. */
    public DeleteBackupRequest {
        Objects.requireNonNull(project, "project");
        Objects.requireNonNull(bundle, "bundle");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<DeleteBackupRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("project", this.project);
        document.put("bundle", this.bundle);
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
        return new Builder().project(this.project).bundle(this.bundle).dryRun(this.dryRun);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "DeleteBackupRequest[project, bundle, dryRun]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String project;
        private @Nullable String bundle;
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
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public DeleteBackupRequest build() {
            return new DeleteBackupRequest(
                    Objects.requireNonNull(this.project, "project"),
                    Objects.requireNonNull(this.bundle, "bundle"),
                    this.dryRun);
        }
    }
}
