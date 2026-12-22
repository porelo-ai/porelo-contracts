package org.fuin.porelo.contracts.planner;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.DraftReading;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The record ResaveRequest.
 *
 * @param save A save's group of commands, drawn by the planner when the window's save is taken;
 *     opaque to the window, which compares it only for equality and sends it back to resend or drop
 *     the group.
 */
public record ResaveRequest(String save) implements WireRecord {

    /** How it is read. */
    public static final Shape<ResaveRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String save = members_.required("save", Shapes.TEXT);
                        if (!members_.sound() || save == null) {
                            return null;
                        }
                        return new ResaveRequest(save);
                    });

    /** Refuses a missing member and copies the lists. */
    public ResaveRequest {
        Objects.requireNonNull(save, "save");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ResaveRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    /**
     * Reads what can be read of a document already parsed.
     *
     * @param document What Json parsed.
     * @return The draft and every fault, the same as {@link #read} gives.
     */
    public static DraftReading<Draft> readDraft(final @Nullable Object document) {
        return Shapes.readDraft(Draft.SHAPE, Draft.EMPTY, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("save", this.save);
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
        return new Builder().save(this.save);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ResaveRequest[save]";
    }

    /**
     * What could be read; a member is absent when it was missing or unreadable, and the faults say
     * which.
     *
     * @param save As {@link ResaveRequest#save}.
     */
    public record Draft(@Nullable String save) {

        /** How it is read. */
        public static final Shape<Draft> SHAPE =
                Shapes.object(members_ -> new Draft(members_.required("save", Shapes.TEXT)));

        /** The draft with nothing in it. */
        public static final Draft EMPTY = new Draft(null);

        /** Names the members, never a value. */
        @Override
        public String toString() {
            return "ResaveRequest.Draft[save]";
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String save;

        private Builder() {}

        /**
         * Sets save.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder save(final String value) {
            this.save = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ResaveRequest build() {
            return new ResaveRequest(Objects.requireNonNull(this.save, "save"));
        }
    }
}
