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
 * How much of a RoomMembers reading there is when its reply holds only the first members.
 *
 * @param reading Names the reading, which the daemon keeps ten minutes for RoomMembersPage: 32
 *     lowercase hexadecimal digits.
 * @param members How many members the reading holds.
 * @param next Where the next page starts, as RoomMembersPage.from.
 */
public record RoomMembersPaged(String reading, long members, long next) implements WireRecord {

    /** How it is read. */
    public static final Shape<RoomMembersPaged> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String reading = members_.required("reading", Shapes.TEXT);
                        final Long members = members_.required("members", Shapes.WHOLE);
                        final Long next = members_.required("next", Shapes.WHOLE);
                        if (!members_.sound()
                                || reading == null
                                || members == null
                                || next == null) {
                            return null;
                        }
                        return new RoomMembersPaged(reading, members, next);
                    });

    /** Refuses a missing member and copies the lists. */
    public RoomMembersPaged {
        Objects.requireNonNull(reading, "reading");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<RoomMembersPaged> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("reading", this.reading);
        document.put("members", this.members);
        document.put("next", this.next);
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
        return new Builder().reading(this.reading).members(this.members).next(this.next);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "RoomMembersPaged[reading, members, next]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String reading;
        private @Nullable Long members;
        private @Nullable Long next;

        private Builder() {}

        /**
         * Sets reading.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder reading(final String value) {
            this.reading = value;
            return this;
        }

        /**
         * Sets members.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder members(final long value) {
            this.members = value;
            return this;
        }

        /**
         * Sets next.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder next(final long value) {
            this.next = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public RoomMembersPaged build() {
            return new RoomMembersPaged(
                    Objects.requireNonNull(this.reading, "reading"),
                    Objects.requireNonNull(this.members, "members"),
                    Objects.requireNonNull(this.next, "next"));
        }
    }
}
