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
 * Someone who has joined a conversation of a project.
 *
 * @param person The name join was given.
 * @param user The account the transport made for them.
 */
public record MessageMember(String person, String user) implements WireRecord {

    /** How it is read. */
    public static final Shape<MessageMember> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String person = members_.required("person", Shapes.TEXT);
                        final String user = members_.required("user", Shapes.TEXT);
                        if (!members_.sound() || person == null || user == null) {
                            return null;
                        }
                        return new MessageMember(person, user);
                    });

    /** Refuses a missing member and copies the lists. */
    public MessageMember {
        Objects.requireNonNull(person, "person");
        Objects.requireNonNull(user, "user");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<MessageMember> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("person", this.person);
        document.put("user", this.user);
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
        return new Builder().person(this.person).user(this.user);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "MessageMember[person, user]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String person;
        private @Nullable String user;

        private Builder() {}

        /**
         * Sets person.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder person(final String value) {
            this.person = value;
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
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public MessageMember build() {
            return new MessageMember(
                    Objects.requireNonNull(this.person, "person"),
                    Objects.requireNonNull(this.user, "user"));
        }
    }
}
