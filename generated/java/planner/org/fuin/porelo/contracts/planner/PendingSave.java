package org.fuin.porelo.contracts.planner;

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
 * A save of the project's queue not yet ended: QUEUED while it waits whole, SAVING while it is
 * being written or a part of it is written and the rest waits, with what it changes, in the lines
 * `GET /projects/{project}/saves` carries, each naming its item as `target`.
 *
 * @param id A save's group of commands, drawn by the planner when the window's save is taken;
 *     opaque to the window, which compares it only for equality and sends it back to resend or drop
 *     the group.
 * @param state The member state.
 * @param changes The member changes.
 */
public record PendingSave(String id, String state, List<HeldChange> changes) implements WireRecord {

    /** How it is read. */
    public static final Shape<PendingSave> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String id = members_.required("id", Shapes.TEXT);
                        final String state = members_.required("state", Shapes.TEXT);
                        final List<HeldChange> changes =
                                members_.required("changes", Shapes.list(HeldChange.SHAPE));
                        if (!members_.sound() || id == null || state == null || changes == null) {
                            return null;
                        }
                        return new PendingSave(id, state, changes);
                    });

    /** Refuses a missing member and copies the lists. */
    public PendingSave {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(state, "state");
        changes = List.copyOf(changes);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PendingSave> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("id", this.id);
        document.put("state", this.state);
        document.put("changes", Shapes.each(this.changes, each1 -> each1.toDocument()));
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
        return new Builder().id(this.id).state(this.state).changes(this.changes);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PendingSave[id, state, changes]";
    }

    /** The words {@code state} has today; a reader passes over one it does not know. */
    public static final class StateWords {
        /** QUEUED. */
        public static final String QUEUED = "QUEUED";

        /** SAVING. */
        public static final String SAVING = "SAVING";

        private StateWords() {
            throw new UnsupportedOperationException("Utility class");
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String id;
        private @Nullable String state;
        private @Nullable List<HeldChange> changes;

        private Builder() {}

        /**
         * Sets id.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder id(final String value) {
            this.id = value;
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
         * Sets changes.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder changes(final List<HeldChange> value) {
            this.changes = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PendingSave build() {
            return new PendingSave(
                    Objects.requireNonNull(this.id, "id"),
                    Objects.requireNonNull(this.state, "state"),
                    Objects.requireNonNull(this.changes, "changes"));
        }
    }
}
