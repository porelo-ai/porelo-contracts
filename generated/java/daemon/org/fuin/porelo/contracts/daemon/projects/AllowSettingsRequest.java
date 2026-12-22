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
 * The request of AllowSettings.
 *
 * @param repository The member repository.
 * @param hash The member hash.
 * @param project The member project.
 */
public record AllowSettingsRequest(String repository, String hash, @Nullable String project)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<AllowSettingsRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String repository = members_.required("repository", Shapes.TEXT);
                        final String hash = members_.required("hash", Shapes.TEXT);
                        final String project = members_.optional("project", Shapes.TEXT);
                        if (!members_.sound() || repository == null || hash == null) {
                            return null;
                        }
                        return new AllowSettingsRequest(repository, hash, project);
                    });

    /** Refuses a missing member and copies the lists. */
    public AllowSettingsRequest {
        Objects.requireNonNull(repository, "repository");
        Objects.requireNonNull(hash, "hash");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<AllowSettingsRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("repository", this.repository);
        document.put("hash", this.hash);
        if (this.project != null) {
            document.put("project", this.project);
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
        return new Builder().repository(this.repository).hash(this.hash).project(this.project);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "AllowSettingsRequest[repository, hash, project]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String repository;
        private @Nullable String hash;
        private @Nullable String project;

        private Builder() {}

        /**
         * Sets repository.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder repository(final String value) {
            this.repository = value;
            return this;
        }

        /**
         * Sets hash.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder hash(final String value) {
            this.hash = value;
            return this;
        }

        /**
         * Sets project.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder project(final @Nullable String value) {
            this.project = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public AllowSettingsRequest build() {
            return new AllowSettingsRequest(
                    Objects.requireNonNull(this.repository, "repository"),
                    Objects.requireNonNull(this.hash, "hash"),
                    this.project);
        }
    }
}
