package org.fuin.porelo.contracts.planner;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * Why the planner's last look at the tracker failed. The board stays as confirmedAt says; the
 * planner looks again by itself, for a rate limit not before retryAt. Absent after a look that
 * answered.
 *
 * @param kind RateLimited when the tracker's rate limit is reached, Unreachable when the tracker or
 *     the adapter could not be reached, Refused when the tracker refused the look.
 * @param message What the tracker or the adapter said, with no secret in it.
 * @param retryAt For a rate limit, the time the planner looks again; absent when the tracker named
 *     none.
 */
public record LookFailure(String kind, String message, @Nullable String retryAt)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<LookFailure> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String kind = members_.required("kind", Shapes.TEXT);
                        final String message = members_.required("message", Shapes.TEXT);
                        final String retryAt = members_.optional("retryAt", Shapes.TEXT);
                        if (!members_.sound() || kind == null || message == null) {
                            return null;
                        }
                        return new LookFailure(kind, message, retryAt);
                    });

    /** Refuses a missing member and copies the lists. */
    public LookFailure {
        Objects.requireNonNull(kind, "kind");
        Objects.requireNonNull(message, "message");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<LookFailure> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("kind", this.kind);
        document.put("message", this.message);
        if (this.retryAt != null) {
            document.put("retryAt", this.retryAt);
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
        return new Builder().kind(this.kind).message(this.message).retryAt(this.retryAt);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "LookFailure[kind, message, retryAt]";
    }

    /** The words {@code kind} has today; a reader passes over one it does not know. */
    public static final class KindWords {
        /** RateLimited. */
        public static final String RATE_LIMITED = "RateLimited";

        /** Unreachable. */
        public static final String UNREACHABLE = "Unreachable";

        /** Refused. */
        public static final String REFUSED = "Refused";

        private KindWords() {
            throw new UnsupportedOperationException("Utility class");
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String kind;
        private @Nullable String message;
        private @Nullable String retryAt;

        private Builder() {}

        /**
         * Sets kind.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder kind(final String value) {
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
         * Sets retryAt.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder retryAt(final @Nullable String value) {
            this.retryAt = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public LookFailure build() {
            return new LookFailure(
                    Objects.requireNonNull(this.kind, "kind"),
                    Objects.requireNonNull(this.message, "message"),
                    this.retryAt);
        }
    }
}
