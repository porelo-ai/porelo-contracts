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
 * Whether this computer, the WSL distribution on Windows, has what plans need, as Porelo reads it.
 * READY, the Matrix homeserver is installed: the planner makes plans. HOMESERVER_REMOVING, it is
 * being removed: plans are read and go on until it is gone, and no draft is released.
 * HOMESERVER_MISSING, it is not installed, or not completely: a story's tasks run one after the
 * other with no plan, whatever else is installed. UNREADABLE names why it cannot be read: the
 * planner then makes no plan write and the board still reads and moves. The mock mode answers
 * READY.
 *
 * @param kind The member kind.
 * @param reason Under UNREADABLE, why the installation cannot be read.
 */
public record Installation(String kind, @Nullable String reason) implements WireRecord {

    /** How it is read. */
    public static final Shape<Installation> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String kind = members_.required("kind", Shapes.TEXT);
                        final String reason = members_.optional("reason", Shapes.TEXT);
                        if (!members_.sound() || kind == null) {
                            return null;
                        }
                        return new Installation(kind, reason);
                    });

    /** Refuses a missing member and copies the lists. */
    public Installation {
        Objects.requireNonNull(kind, "kind");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<Installation> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("kind", this.kind);
        if (this.reason != null) {
            document.put("reason", this.reason);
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
        return new Builder().kind(this.kind).reason(this.reason);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "Installation[kind, reason]";
    }

    /** The words {@code kind} has today; a reader passes over one it does not know. */
    public static final class KindWords {
        /** READY. */
        public static final String READY = "READY";

        /** HOMESERVER_REMOVING. */
        public static final String HOMESERVER_REMOVING = "HOMESERVER_REMOVING";

        /** HOMESERVER_MISSING. */
        public static final String HOMESERVER_MISSING = "HOMESERVER_MISSING";

        /** UNREADABLE. */
        public static final String UNREADABLE = "UNREADABLE";

        private KindWords() {
            throw new UnsupportedOperationException("Utility class");
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String kind;
        private @Nullable String reason;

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
         * Sets reason.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder reason(final @Nullable String value) {
            this.reason = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public Installation build() {
            return new Installation(Objects.requireNonNull(this.kind, "kind"), this.reason);
        }
    }
}
