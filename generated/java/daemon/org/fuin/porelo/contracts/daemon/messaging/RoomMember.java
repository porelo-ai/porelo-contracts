package org.fuin.porelo.contracts.daemon.messaging;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * Transport claims for display, never authority to deliver a message or act on a task.
 *
 * @param id The account's id in the room.
 * @param shown The name the room shows for it.
 * @param state join or invite.
 * @param kind task, person, helper or other. An other member is never taken as a task.
 * @param task Present only for a task recorded on this machine as belonging to the requested
 *     project. Only this account's own task members are included.
 */
public record RoomMember(String id, String shown, String state, String kind, @Nullable String task)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<RoomMember> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String id = members_.required("id", Shapes.TEXT);
                        final String shown = members_.required("shown", Shapes.TEXT);
                        final String state = members_.required("state", Shapes.TEXT);
                        final String kind = members_.required("kind", Shapes.TEXT);
                        final String task = members_.optional("task", Shapes.TEXT);
                        if (!members_.sound()
                                || id == null
                                || shown == null
                                || state == null
                                || kind == null) {
                            return null;
                        }
                        return new RoomMember(id, shown, state, kind, task);
                    });

    /** Refuses a missing member and copies the lists. */
    public RoomMember {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(shown, "shown");
        Objects.requireNonNull(state, "state");
        Objects.requireNonNull(kind, "kind");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<RoomMember> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("id", this.id);
        document.put("shown", this.shown);
        document.put("state", this.state);
        document.put("kind", this.kind);
        if (this.task != null) {
            document.put("task", this.task);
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
                .id(this.id)
                .shown(this.shown)
                .state(this.state)
                .kind(this.kind)
                .task(this.task);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "RoomMember[id, shown, state, kind, task]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String id;
        private @Nullable String shown;
        private @Nullable String state;
        private @Nullable String kind;
        private @Nullable String task;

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
         * Sets shown.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder shown(final String value) {
            this.shown = value;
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
         * Sets task.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder task(final @Nullable String value) {
            this.task = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public RoomMember build() {
            return new RoomMember(
                    Objects.requireNonNull(this.id, "id"),
                    Objects.requireNonNull(this.shown, "shown"),
                    Objects.requireNonNull(this.state, "state"),
                    Objects.requireNonNull(this.kind, "kind"),
                    this.task);
        }
    }
}
