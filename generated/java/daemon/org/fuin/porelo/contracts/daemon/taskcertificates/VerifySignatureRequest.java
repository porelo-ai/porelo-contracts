package org.fuin.porelo.contracts.daemon.taskcertificates;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.fuin.porelo.contracts.daemon.common.ToolAccess;
import org.jspecify.annotations.Nullable;

/**
 * The request of VerifySignature.
 *
 * @param service The member service.
 * @param project The member project.
 * @param bytes The member bytes.
 * @param signature The member signature.
 * @param operation The service's own name for the operation the request asks for. Required but for
 *     the kinds sampling and none.
 * @param kind Absent means tool. none is a request that is no operation, such as reading the
 *     service's own description.
 * @param access What the service says the operation does; absent when it does not say, and then no
 *     grant by access covers it.
 */
public record VerifySignatureRequest(
        String service,
        String project,
        String bytes,
        String signature,
        @Nullable String operation,
        @Nullable RequestKind kind,
        @Nullable ToolAccess access)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<VerifySignatureRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String service = members_.required("service", Shapes.TEXT);
                        final String project = members_.required("project", Shapes.TEXT);
                        final String bytes = members_.required("bytes", Shapes.TEXT);
                        final String signature = members_.required("signature", Shapes.TEXT);
                        final String operation = members_.optional("operation", Shapes.TEXT);
                        final RequestKind kind =
                                members_.optional("kind", Shapes.word(RequestKind::of));
                        final ToolAccess access =
                                members_.optional("access", Shapes.word(ToolAccess::of));
                        if (!members_.sound()
                                || service == null
                                || project == null
                                || bytes == null
                                || signature == null) {
                            return null;
                        }
                        return new VerifySignatureRequest(
                                service, project, bytes, signature, operation, kind, access);
                    });

    /** Refuses a missing member and copies the lists. */
    public VerifySignatureRequest {
        Objects.requireNonNull(service, "service");
        Objects.requireNonNull(project, "project");
        Objects.requireNonNull(bytes, "bytes");
        Objects.requireNonNull(signature, "signature");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<VerifySignatureRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("service", this.service);
        document.put("project", this.project);
        document.put("bytes", this.bytes);
        document.put("signature", this.signature);
        if (this.operation != null) {
            document.put("operation", this.operation);
        }
        if (this.kind != null) {
            document.put("kind", this.kind.text());
        }
        if (this.access != null) {
            document.put("access", this.access.text());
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
                .service(this.service)
                .project(this.project)
                .bytes(this.bytes)
                .signature(this.signature)
                .operation(this.operation)
                .kind(this.kind)
                .access(this.access);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "VerifySignatureRequest[service, project, bytes, signature, operation, kind,"
                   + " access]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String service;
        private @Nullable String project;
        private @Nullable String bytes;
        private @Nullable String signature;
        private @Nullable String operation;
        private @Nullable RequestKind kind;
        private @Nullable ToolAccess access;

        private Builder() {}

        /**
         * Sets service.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder service(final String value) {
            this.service = value;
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
         * Sets bytes.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder bytes(final String value) {
            this.bytes = value;
            return this;
        }

        /**
         * Sets signature.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder signature(final String value) {
            this.signature = value;
            return this;
        }

        /**
         * Sets operation.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder operation(final @Nullable String value) {
            this.operation = value;
            return this;
        }

        /**
         * Sets kind.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder kind(final @Nullable RequestKind value) {
            this.kind = value;
            return this;
        }

        /**
         * Sets access.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder access(final @Nullable ToolAccess value) {
            this.access = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public VerifySignatureRequest build() {
            return new VerifySignatureRequest(
                    Objects.requireNonNull(this.service, "service"),
                    Objects.requireNonNull(this.project, "project"),
                    Objects.requireNonNull(this.bytes, "bytes"),
                    Objects.requireNonNull(this.signature, "signature"),
                    this.operation,
                    this.kind,
                    this.access);
        }
    }
}
