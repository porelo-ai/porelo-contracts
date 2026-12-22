package org.fuin.porelo.contracts.daemon.taskcertificates;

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
 * The request of CertifyStock.
 *
 * @param project The member project.
 * @param purpose The member purpose.
 * @param certificates The member certificates.
 */
public record CertifyStockRequest(String project, String purpose, List<String> certificates)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<CertifyStockRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String project = members_.required("project", Shapes.TEXT);
                        final String purpose = members_.required("purpose", Shapes.TEXT);
                        final List<String> certificates =
                                members_.required("certificates", Shapes.list(Shapes.TEXT));
                        if (!members_.sound()
                                || project == null
                                || purpose == null
                                || certificates == null) {
                            return null;
                        }
                        return new CertifyStockRequest(project, purpose, certificates);
                    });

    /** Refuses a missing member and copies the lists. */
    public CertifyStockRequest {
        Objects.requireNonNull(project, "project");
        Objects.requireNonNull(purpose, "purpose");
        certificates = List.copyOf(certificates);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<CertifyStockRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("project", this.project);
        document.put("purpose", this.purpose);
        document.put("certificates", this.certificates);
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
                .purpose(this.purpose)
                .certificates(this.certificates);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "CertifyStockRequest[project, purpose, certificates]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String project;
        private @Nullable String purpose;
        private @Nullable List<String> certificates;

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
         * Sets purpose.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder purpose(final String value) {
            this.purpose = value;
            return this;
        }

        /**
         * Sets certificates.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder certificates(final List<String> value) {
            this.certificates = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public CertifyStockRequest build() {
            return new CertifyStockRequest(
                    Objects.requireNonNull(this.project, "project"),
                    Objects.requireNonNull(this.purpose, "purpose"),
                    Objects.requireNonNull(this.certificates, "certificates"));
        }
    }
}
