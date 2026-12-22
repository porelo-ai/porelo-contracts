package org.fuin.porelo.contracts.daemon.projects;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.fuin.porelo.contracts.daemon.common.MissingCredential;
import org.jspecify.annotations.Nullable;

/**
 * An instance that could not answer, and why.
 *
 * @param instance The member instance.
 * @param reason no-credential, vault-locked, credential-refused (renew it), not-supported (its
 *     adapter lists no repositories), rate-limited, unreachable, forge-answer (it could not be
 *     read) or bounds (more than 100 pages, never cut short). Show an unknown one by detail.
 * @param detail The member detail.
 * @param missing With no-credential.
 */
public record ForgeRefusal(
        String instance, String reason, String detail, @Nullable MissingCredential missing)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<ForgeRefusal> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String instance = members_.required("instance", Shapes.TEXT);
                        final String reason = members_.required("reason", Shapes.TEXT);
                        final String detail = members_.required("detail", Shapes.TEXT);
                        final MissingCredential missing =
                                members_.optional("missing", MissingCredential.SHAPE);
                        if (!members_.sound()
                                || instance == null
                                || reason == null
                                || detail == null) {
                            return null;
                        }
                        return new ForgeRefusal(instance, reason, detail, missing);
                    });

    /** Refuses a missing member and copies the lists. */
    public ForgeRefusal {
        Objects.requireNonNull(instance, "instance");
        Objects.requireNonNull(reason, "reason");
        Objects.requireNonNull(detail, "detail");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ForgeRefusal> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("instance", this.instance);
        document.put("reason", this.reason);
        document.put("detail", this.detail);
        if (this.missing != null) {
            document.put("missing", this.missing.toDocument());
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
                .instance(this.instance)
                .reason(this.reason)
                .detail(this.detail)
                .missing(this.missing);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ForgeRefusal[instance, reason, detail, missing]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String instance;
        private @Nullable String reason;
        private @Nullable String detail;
        private @Nullable MissingCredential missing;

        private Builder() {}

        /**
         * Sets instance.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder instance(final String value) {
            this.instance = value;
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
         * Sets detail.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder detail(final String value) {
            this.detail = value;
            return this;
        }

        /**
         * Sets missing.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder missing(final @Nullable MissingCredential value) {
            this.missing = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ForgeRefusal build() {
            return new ForgeRefusal(
                    Objects.requireNonNull(this.instance, "instance"),
                    Objects.requireNonNull(this.reason, "reason"),
                    Objects.requireNonNull(this.detail, "detail"),
                    this.missing);
        }
    }
}
