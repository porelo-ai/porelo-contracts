package org.fuin.porelo.contracts.daemon.taskcertificates;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The answer of VerifySignature.
 *
 * @param principal task:&lt;project&gt;:&lt;task&gt;, the certificate's one principal.
 * @param project The member project.
 * @param task The task's name within the project.
 */
public record VerifySignatureAnswer(String principal, String project, String task)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<VerifySignatureAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String principal = members_.required("principal", Shapes.TEXT);
                        final String project = members_.required("project", Shapes.TEXT);
                        final String task = members_.required("task", Shapes.TEXT);
                        if (!members_.sound()
                                || principal == null
                                || project == null
                                || task == null) {
                            return null;
                        }
                        return new VerifySignatureAnswer(principal, project, task);
                    });

    /** Refuses a missing member and copies the lists. */
    public VerifySignatureAnswer {
        Objects.requireNonNull(principal, "principal");
        Objects.requireNonNull(project, "project");
        Objects.requireNonNull(task, "task");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<VerifySignatureAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("principal", this.principal);
        document.put("project", this.project);
        document.put("task", this.task);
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
        return new Builder().principal(this.principal).project(this.project).task(this.task);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "VerifySignatureAnswer[principal, project, task]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String principal;
        private @Nullable String project;
        private @Nullable String task;

        private Builder() {}

        /**
         * Sets principal.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder principal(final String value) {
            this.principal = value;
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
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public VerifySignatureAnswer build() {
            return new VerifySignatureAnswer(
                    Objects.requireNonNull(this.principal, "principal"),
                    Objects.requireNonNull(this.project, "project"),
                    Objects.requireNonNull(this.task, "task"));
        }
    }
}
