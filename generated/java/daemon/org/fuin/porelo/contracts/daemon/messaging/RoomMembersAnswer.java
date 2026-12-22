package org.fuin.porelo.contracts.daemon.messaging;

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
 * The answer of RoomMembers.
 *
 * @param room The member room.
 * @param members The member members.
 * @param paged How much of a RoomMembers reading there is when its reply holds only the first
 *     members.
 */
public record RoomMembersAnswer(
        String room, List<RoomMember> members, @Nullable RoomMembersPaged paged)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<RoomMembersAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String room = members_.required("room", Shapes.TEXT);
                        final List<RoomMember> members =
                                members_.required("members", Shapes.list(RoomMember.SHAPE));
                        final RoomMembersPaged paged =
                                members_.optional("paged", RoomMembersPaged.SHAPE);
                        if (!members_.sound() || room == null || members == null) {
                            return null;
                        }
                        return new RoomMembersAnswer(room, members, paged);
                    });

    /** Refuses a missing member and copies the lists. */
    public RoomMembersAnswer {
        Objects.requireNonNull(room, "room");
        members = List.copyOf(members);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<RoomMembersAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("room", this.room);
        document.put("members", Shapes.each(this.members, each1 -> each1.toDocument()));
        if (this.paged != null) {
            document.put("paged", this.paged.toDocument());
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
        return new Builder().room(this.room).members(this.members).paged(this.paged);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "RoomMembersAnswer[room, members, paged]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String room;
        private @Nullable List<RoomMember> members;
        private @Nullable RoomMembersPaged paged;

        private Builder() {}

        /**
         * Sets room.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder room(final String value) {
            this.room = value;
            return this;
        }

        /**
         * Sets members.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder members(final List<RoomMember> value) {
            this.members = value;
            return this;
        }

        /**
         * Sets paged.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder paged(final @Nullable RoomMembersPaged value) {
            this.paged = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public RoomMembersAnswer build() {
            return new RoomMembersAnswer(
                    Objects.requireNonNull(this.room, "room"),
                    Objects.requireNonNull(this.members, "members"),
                    this.paged);
        }
    }
}
