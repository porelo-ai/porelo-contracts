package org.fuin.porelo.contracts.adapter.issues;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * Why something failed; which of the optional members are given depends on the kind.
 *
 * @param kind Why something failed. One of `rateLimited`, `credentialRefused`, `notFound`,
 *     `notSupported`, `invalid`, `refused`, `unreachable`, `notLoaded`, `internal`.
 * @param message The member message.
 * @param retryAfter The member retryAfter.
 * @param what The member what.
 * @param capability The member capability.
 * @param part One part of an issue; field names the field for the kind boardField alone.
 */
public record Failure(
        FailureKind kind,
        String message,
        @Nullable Long retryAfter,
        @Nullable String what,
        @Nullable String capability,
        @Nullable Part part)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<Failure> SHAPE =
            Shapes.object(
                    members_ -> {
                        final FailureKind kind =
                                members_.required("kind", Shapes.word(FailureKind::of));
                        final String message = members_.required("message", Shapes.TEXT);
                        final Long retryAfter = members_.optional("retryAfter", Shapes.WHOLE);
                        final String what = members_.optional("what", Shapes.TEXT);
                        final String capability = members_.optional("capability", Shapes.TEXT);
                        final Part part = members_.optional("part", Part.SHAPE);
                        if (!members_.sound() || kind == null || message == null) {
                            return null;
                        }
                        return new Failure(kind, message, retryAfter, what, capability, part);
                    });

    /** Refuses a missing member and copies the lists. */
    public Failure {
        Objects.requireNonNull(kind, "kind");
        Objects.requireNonNull(message, "message");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<Failure> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("kind", this.kind.text());
        document.put("message", this.message);
        if (this.retryAfter != null) {
            document.put("retryAfter", this.retryAfter);
        }
        if (this.what != null) {
            document.put("what", this.what);
        }
        if (this.capability != null) {
            document.put("capability", this.capability);
        }
        if (this.part != null) {
            document.put("part", this.part.toDocument());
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
                .kind(this.kind)
                .message(this.message)
                .retryAfter(this.retryAfter)
                .what(this.what)
                .capability(this.capability)
                .part(this.part);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "Failure[kind, message, retryAfter, what, capability, part]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable FailureKind kind;
        private @Nullable String message;
        private @Nullable Long retryAfter;
        private @Nullable String what;
        private @Nullable String capability;
        private @Nullable Part part;

        private Builder() {}

        /**
         * Sets kind.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder kind(final FailureKind value) {
            this.kind = value;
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
         * Sets retryAfter.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder retryAfter(final @Nullable Long value) {
            this.retryAfter = value;
            return this;
        }

        /**
         * Sets what.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder what(final @Nullable String value) {
            this.what = value;
            return this;
        }

        /**
         * Sets capability.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder capability(final @Nullable String value) {
            this.capability = value;
            return this;
        }

        /**
         * Sets part.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder part(final @Nullable Part value) {
            this.part = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public Failure build() {
            return new Failure(
                    Objects.requireNonNull(this.kind, "kind"),
                    Objects.requireNonNull(this.message, "message"),
                    this.retryAfter,
                    this.what,
                    this.capability,
                    this.part);
        }
    }
}
