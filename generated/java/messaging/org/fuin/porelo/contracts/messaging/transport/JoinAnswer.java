package org.fuin.porelo.contracts.messaging.transport;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * What `join` prints, answered once and never kept.
 *
 * @param where Where a person signs in to read the conversation.
 * @param user The account made for the person, not blank.
 * @param room The room, not blank.
 * @param shown What the person is told on the command line, in the transport's own words.
 */
public record JoinAnswer(Where where, String user, String room, @Nullable String shown)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<JoinAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Where where = members_.required("where", Where.SHAPE);
                        final String user = members_.required("user", Shapes.TEXT);
                        final String room = members_.required("room", Shapes.TEXT);
                        final String shown = members_.optional("shown", Shapes.TEXT);
                        if (!members_.sound() || where == null || user == null || room == null) {
                            return null;
                        }
                        return new JoinAnswer(where, user, room, shown);
                    });

    /** Refuses a missing member and copies the lists. */
    public JoinAnswer {
        Objects.requireNonNull(where, "where");
        Objects.requireNonNull(user, "user");
        Objects.requireNonNull(room, "room");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<JoinAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("where", this.where.toDocument());
        document.put("user", this.user);
        document.put("room", this.room);
        if (this.shown != null) {
            document.put("shown", this.shown);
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
        return new Builder().where(this.where).user(this.user).room(this.room).shown(this.shown);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "JoinAnswer[where, user, room, shown]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable Where where;
        private @Nullable String user;
        private @Nullable String room;
        private @Nullable String shown;

        private Builder() {}

        /**
         * Sets where.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder where(final Where value) {
            this.where = value;
            return this;
        }

        /**
         * Sets user.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder user(final String value) {
            this.user = value;
            return this;
        }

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
         * Sets shown.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder shown(final @Nullable String value) {
            this.shown = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public JoinAnswer build() {
            return new JoinAnswer(
                    Objects.requireNonNull(this.where, "where"),
                    Objects.requireNonNull(this.user, "user"),
                    Objects.requireNonNull(this.room, "room"),
                    this.shown);
        }
    }
}
