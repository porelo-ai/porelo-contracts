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
 * A credential somebody has to authorize.
 *
 * @param credential The vault entry that names the service; pass it to Authorize as 'name'.
 * @param task The task that needed it, or "".
 * @param project That task's project, or "".
 * @param state never, ended or granted.
 * @param at When it was raised - or, for granted, when the grant was seen - ISO 8601.
 */
public record AuthorizationNeeded(
        String credential, String task, String project, String state, String at)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<AuthorizationNeeded> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String credential = members_.required("credential", Shapes.TEXT);
                        final String task = members_.required("task", Shapes.TEXT);
                        final String project = members_.required("project", Shapes.TEXT);
                        final String state = members_.required("state", Shapes.TEXT);
                        final String at = members_.required("at", Shapes.TEXT);
                        if (!members_.sound()
                                || credential == null
                                || task == null
                                || project == null
                                || state == null
                                || at == null) {
                            return null;
                        }
                        return new AuthorizationNeeded(credential, task, project, state, at);
                    });

    /** Refuses a missing member and copies the lists. */
    public AuthorizationNeeded {
        Objects.requireNonNull(credential, "credential");
        Objects.requireNonNull(task, "task");
        Objects.requireNonNull(project, "project");
        Objects.requireNonNull(state, "state");
        Objects.requireNonNull(at, "at");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<AuthorizationNeeded> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("credential", this.credential);
        document.put("task", this.task);
        document.put("project", this.project);
        document.put("state", this.state);
        document.put("at", this.at);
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
                .credential(this.credential)
                .task(this.task)
                .project(this.project)
                .state(this.state)
                .at(this.at);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "AuthorizationNeeded[credential, task, project, state, at]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String credential;
        private @Nullable String task;
        private @Nullable String project;
        private @Nullable String state;
        private @Nullable String at;

        private Builder() {}

        /**
         * Sets credential.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder credential(final String value) {
            this.credential = value;
            return this;
        }

        /**
         * Sets task.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder task(final String value) {
            this.task = value;
            return this;
        }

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
         * Sets state.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder state(final String value) {
            this.state = value;
            return this;
        }

        /**
         * Sets at.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder at(final String value) {
            this.at = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public AuthorizationNeeded build() {
            return new AuthorizationNeeded(
                    Objects.requireNonNull(this.credential, "credential"),
                    Objects.requireNonNull(this.task, "task"),
                    Objects.requireNonNull(this.project, "project"),
                    Objects.requireNonNull(this.state, "state"),
                    Objects.requireNonNull(this.at, "at"));
        }
    }
}
