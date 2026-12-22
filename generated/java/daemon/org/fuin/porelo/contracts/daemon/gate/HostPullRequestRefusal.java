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
 * A carried repository whose reviews could not be read this round while the others' were.
 *
 * @param repository The repository key in project.yml.
 * @param reason forge-access (the forge says its copy is not there for the person: not made yet or
 *     the person is not admitted), forge (the forge or its adapter did not answer), forge-answer
 *     (the answer cannot be taken, or a review is found in neither ended list), or not-carried (an
 *     earlier row of a repository the host no longer carries).
 * @param status The forge's HTTP status; always absent, since the forge is asked through its
 *     adapter, which gives none.
 * @param path The path asked; always absent for the same reason.
 * @param message Porelo's words with what to do; never the forge's words, an address or the token.
 */
public record HostPullRequestRefusal(
        String repository,
        String reason,
        @Nullable Long status,
        @Nullable String path,
        String message)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<HostPullRequestRefusal> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String repository = members_.required("repository", Shapes.TEXT);
                        final String reason = members_.required("reason", Shapes.TEXT);
                        final Long status = members_.optional("status", Shapes.WHOLE);
                        final String path = members_.optional("path", Shapes.TEXT);
                        final String message = members_.required("message", Shapes.TEXT);
                        if (!members_.sound()
                                || repository == null
                                || reason == null
                                || message == null) {
                            return null;
                        }
                        return new HostPullRequestRefusal(
                                repository, reason, status, path, message);
                    });

    /** Refuses a missing member and copies the lists. */
    public HostPullRequestRefusal {
        Objects.requireNonNull(repository, "repository");
        Objects.requireNonNull(reason, "reason");
        Objects.requireNonNull(message, "message");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<HostPullRequestRefusal> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("repository", this.repository);
        document.put("reason", this.reason);
        if (this.status != null) {
            document.put("status", this.status);
        }
        if (this.path != null) {
            document.put("path", this.path);
        }
        document.put("message", this.message);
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
                .repository(this.repository)
                .reason(this.reason)
                .status(this.status)
                .path(this.path)
                .message(this.message);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "HostPullRequestRefusal[repository, reason, status, path, message]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String repository;
        private @Nullable String reason;
        private @Nullable Long status;
        private @Nullable String path;
        private @Nullable String message;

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
         * Sets reason.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder reason(final String value) {
            this.reason = value;
            return this;
        }

        /**
         * Sets status.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder status(final @Nullable Long value) {
            this.status = value;
            return this;
        }

        /**
         * Sets path.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder path(final @Nullable String value) {
            this.path = value;
            return this;
        }

        /**
         * Sets message.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder message(final String value) {
            this.message = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public HostPullRequestRefusal build() {
            return new HostPullRequestRefusal(
                    Objects.requireNonNull(this.repository, "repository"),
                    Objects.requireNonNull(this.reason, "reason"),
                    this.status,
                    this.path,
                    Objects.requireNonNull(this.message, "message"));
        }
    }
}
