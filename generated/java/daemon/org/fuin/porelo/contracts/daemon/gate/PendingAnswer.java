package org.fuin.porelo.contracts.daemon.gate;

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
 * The answer of Pending.
 *
 * @param mirror Path to the bare mirror the agent pushes into.
 * @param mode offline, gatekeeping or online.
 * @param seededFrom Where the mirror was seeded from, or "" when it was not.
 * @param pending The member pending.
 */
public record PendingAnswer(
        String mirror, String mode, String seededFrom, List<PendingPush> pending)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<PendingAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String mirror = members_.required("mirror", Shapes.TEXT);
                        final String mode = members_.required("mode", Shapes.TEXT);
                        final String seededFrom = members_.required("seededFrom", Shapes.TEXT);
                        final List<PendingPush> pending =
                                members_.required("pending", Shapes.list(PendingPush.SHAPE));
                        if (!members_.sound()
                                || mirror == null
                                || mode == null
                                || seededFrom == null
                                || pending == null) {
                            return null;
                        }
                        return new PendingAnswer(mirror, mode, seededFrom, pending);
                    });

    /** Refuses a missing member and copies the lists. */
    public PendingAnswer {
        Objects.requireNonNull(mirror, "mirror");
        Objects.requireNonNull(mode, "mode");
        Objects.requireNonNull(seededFrom, "seededFrom");
        pending = List.copyOf(pending);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PendingAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("mirror", this.mirror);
        document.put("mode", this.mode);
        document.put("seededFrom", this.seededFrom);
        document.put("pending", Shapes.each(this.pending, each1 -> each1.toDocument()));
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
                .mirror(this.mirror)
                .mode(this.mode)
                .seededFrom(this.seededFrom)
                .pending(this.pending);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PendingAnswer[mirror, mode, seededFrom, pending]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String mirror;
        private @Nullable String mode;
        private @Nullable String seededFrom;
        private @Nullable List<PendingPush> pending;

        private Builder() {}

        /**
         * Sets mirror.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder mirror(final String value) {
            this.mirror = value;
            return this;
        }

        /**
         * Sets mode.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder mode(final String value) {
            this.mode = value;
            return this;
        }

        /**
         * Sets seededFrom.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder seededFrom(final String value) {
            this.seededFrom = value;
            return this;
        }

        /**
         * Sets pending.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder pending(final List<PendingPush> value) {
            this.pending = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PendingAnswer build() {
            return new PendingAnswer(
                    Objects.requireNonNull(this.mirror, "mirror"),
                    Objects.requireNonNull(this.mode, "mode"),
                    Objects.requireNonNull(this.seededFrom, "seededFrom"),
                    Objects.requireNonNull(this.pending, "pending"));
        }
    }
}
