package org.fuin.porelo.contracts.daemon.vault;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * A repository's read key, registered at the central forge as the project's migration registered
 * it.
 *
 * @param project The project, as the host names it.
 * @param repository The repository at the central forge.
 * @param address Its address at the central forge, https or ssh and without a credential, at the
 *     organization's own forge.
 * @param key_id The deploy key's id at the central forge, above 0.
 * @param title 'porelo host &lt;host&gt; project &lt;project&gt;', exactly.
 * @param public_ The member public.
 * @param private_ As HostIdentityKey's private.
 */
public record HostIdentityRepository(
        String project,
        String repository,
        String address,
        long key_id,
        String title,
        String public_,
        @Nullable String private_)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<HostIdentityRepository> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String project = members_.required("project", Shapes.TEXT);
                        final String repository = members_.required("repository", Shapes.TEXT);
                        final String address = members_.required("address", Shapes.TEXT);
                        final Long key_id = members_.required("key_id", Shapes.WHOLE);
                        final String title = members_.required("title", Shapes.TEXT);
                        final String public_ = members_.required("public", Shapes.TEXT);
                        final String private_ = members_.optional("private", Shapes.TEXT);
                        if (!members_.sound()
                                || project == null
                                || repository == null
                                || address == null
                                || key_id == null
                                || title == null
                                || public_ == null) {
                            return null;
                        }
                        return new HostIdentityRepository(
                                project, repository, address, key_id, title, public_, private_);
                    });

    /** Refuses a missing member and copies the lists. */
    public HostIdentityRepository {
        Objects.requireNonNull(project, "project");
        Objects.requireNonNull(repository, "repository");
        Objects.requireNonNull(address, "address");
        Objects.requireNonNull(title, "title");
        Objects.requireNonNull(public_, "public");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<HostIdentityRepository> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("project", this.project);
        document.put("repository", this.repository);
        document.put("address", this.address);
        document.put("key_id", this.key_id);
        document.put("title", this.title);
        document.put("public", this.public_);
        if (this.private_ != null) {
            document.put("private", this.private_);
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
                .address(this.address)
                .key_id(this.key_id)
                .title(this.title)
                .public_(this.public_)
                .private_(this.private_);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "HostIdentityRepository[project, repository, address, key_id, title, public_,"
                   + " private_]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String project;
        private @Nullable String repository;
        private @Nullable String address;
        private @Nullable Long key_id;
        private @Nullable String title;
        private @Nullable String public_;
        private @Nullable String private_;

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
         * @param value The value.
         * @return This builder.
         */
        public Builder repository(final String value) {
            this.repository = value;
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
         * Sets key_id.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder key_id(final long value) {
            this.key_id = value;
            return this;
        }

        /**
         * Sets title.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder title(final String value) {
            this.title = value;
            return this;
        }

        /**
         * Sets public_.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder public_(final String value) {
            this.public_ = value;
            return this;
        }

        /**
         * Sets private_.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder private_(final @Nullable String value) {
            this.private_ = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public HostIdentityRepository build() {
            return new HostIdentityRepository(
                    Objects.requireNonNull(this.project, "project"),
                    Objects.requireNonNull(this.repository, "repository"),
                    Objects.requireNonNull(this.address, "address"),
                    Objects.requireNonNull(this.key_id, "key_id"),
                    Objects.requireNonNull(this.title, "title"),
                    Objects.requireNonNull(this.public_, "public"),
                    this.private_);
        }
    }
}
