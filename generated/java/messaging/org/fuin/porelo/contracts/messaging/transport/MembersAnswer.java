package org.fuin.porelo.contracts.messaging.transport;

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
 * What `members` prints: every member, however many.
 *
 * @param room The room, at most 1024 characters; absent only while there are no members, as before
 *     `setup`.
 * @param members The member members.
 */
public record MembersAnswer(@Nullable String room, List<Member> members) implements WireRecord {

    /** How it is read. */
    public static final Shape<MembersAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String room = members_.optional("room", Shapes.TEXT);
                        final List<Member> members =
                                members_.required("members", Shapes.list(Member.SHAPE));
                        if (!members_.sound() || members == null) {
                            return null;
                        }
                        return new MembersAnswer(room, members);
                    });

    /** Refuses a missing member and copies the lists. */
    public MembersAnswer {
        members = List.copyOf(members);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<MembersAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        if (this.room != null) {
            document.put("room", this.room);
        }
        document.put("members", Shapes.each(this.members, each1 -> each1.toDocument()));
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
        return new Builder().room(this.room).members(this.members);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "MembersAnswer[room, members]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String room;
        private @Nullable List<Member> members;

        private Builder() {}

        /**
         * Sets room.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder room(final @Nullable String value) {
            this.room = value;
            return this;
        }

        /**
         * Sets members.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder members(final List<Member> value) {
            this.members = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public MembersAnswer build() {
            return new MembersAnswer(this.room, Objects.requireNonNull(this.members, "members"));
        }
    }
}
