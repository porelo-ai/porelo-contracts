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
 * The answer of RoomMembersPage.
 *
 * @param members The member members.
 * @param next Where the next page starts; absent when this page ends the reading.
 */
public record RoomMembersPageAnswer(List<RoomMember> members, @Nullable Long next)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<RoomMembersPageAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<RoomMember> members =
                                members_.required("members", Shapes.list(RoomMember.SHAPE));
                        final Long next = members_.optional("next", Shapes.WHOLE);
                        if (!members_.sound() || members == null) {
                            return null;
                        }
                        return new RoomMembersPageAnswer(members, next);
                    });

    /** Refuses a missing member and copies the lists. */
    public RoomMembersPageAnswer {
        members = List.copyOf(members);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<RoomMembersPageAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("members", Shapes.each(this.members, each1 -> each1.toDocument()));
        if (this.next != null) {
            document.put("next", this.next);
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
        return new Builder().members(this.members).next(this.next);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "RoomMembersPageAnswer[members, next]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<RoomMember> members;
        private @Nullable Long next;

        private Builder() {}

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
         * Sets next.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder next(final @Nullable Long value) {
            this.next = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public RoomMembersPageAnswer build() {
            return new RoomMembersPageAnswer(
                    Objects.requireNonNull(this.members, "members"), this.next);
        }
    }
}
