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
 * What `poll` writes for a person's words, one file each. A message a task sent arrives as it was
 * sent and is not described here.
 *
 * @param sender The account that wrote it.
 * @param account The person's login on this host, only for a sender who is a person's own account
 *     on the project's server.
 * @param to The accounts mentioned; empty or absent, every task of the conversation reads it.
 * @param body The words.
 * @param helpers True when only the room's helper accounts are named: then no task reads it, and
 *     Porelo answers it itself.
 * @param all True when the line is headed for every agent in the room.
 * @param eventId The event's id; the message Porelo makes of it is named after it, so a line read
 *     twice stays one message.
 * @param replyTo The event it answers.
 * @param at When it was written, an instant in UTC.
 * @param direct Whether it was said in a direct chat; Porelo reads none, so anything but false
 *     refuses the file.
 * @param via By which way it came: "room", or absent. Any other way refuses the file.
 */
public record PersonsWords(
        String sender,
        @Nullable String account,
        @Nullable List<String> to,
        String body,
        @Nullable Boolean helpers,
        @Nullable Boolean all,
        @Nullable String eventId,
        @Nullable String replyTo,
        @Nullable String at,
        @Nullable Boolean direct,
        @Nullable String via)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<PersonsWords> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String sender = members_.required("sender", Shapes.TEXT);
                        final String account = members_.optional("account", Shapes.TEXT);
                        final List<String> to = members_.optional("to", Shapes.list(Shapes.TEXT));
                        final String body = members_.required("body", Shapes.TEXT);
                        final Boolean helpers = members_.optional("helpers", Shapes.TRUTH);
                        final Boolean all = members_.optional("all", Shapes.TRUTH);
                        final String eventId = members_.optional("eventId", Shapes.TEXT);
                        final String replyTo = members_.optional("replyTo", Shapes.TEXT);
                        final String at = members_.optional("at", Shapes.TEXT);
                        final Boolean direct = members_.optional("direct", Shapes.TRUTH);
                        final String via = members_.optional("via", Shapes.TEXT);
                        if (!members_.sound() || sender == null || body == null) {
                            return null;
                        }
                        return new PersonsWords(
                                sender, account, to, body, helpers, all, eventId, replyTo, at,
                                direct, via);
                    });

    /** Refuses a missing member and copies the lists. */
    public PersonsWords {
        Objects.requireNonNull(sender, "sender");
        to = to == null ? null : List.copyOf(to);
        Objects.requireNonNull(body, "body");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PersonsWords> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("sender", this.sender);
        if (this.account != null) {
            document.put("account", this.account);
        }
        if (this.to != null) {
            document.put("to", this.to);
        }
        document.put("body", this.body);
        if (this.helpers != null) {
            document.put("helpers", this.helpers);
        }
        if (this.all != null) {
            document.put("all", this.all);
        }
        if (this.eventId != null) {
            document.put("eventId", this.eventId);
        }
        if (this.replyTo != null) {
            document.put("replyTo", this.replyTo);
        }
        if (this.at != null) {
            document.put("at", this.at);
        }
        if (this.direct != null) {
            document.put("direct", this.direct);
        }
        if (this.via != null) {
            document.put("via", this.via);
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
                .sender(this.sender)
                .account(this.account)
                .to(this.to)
                .body(this.body)
                .helpers(this.helpers)
                .all(this.all)
                .eventId(this.eventId)
                .replyTo(this.replyTo)
                .at(this.at)
                .direct(this.direct)
                .via(this.via);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PersonsWords[sender, account, to, body, helpers, all, eventId, replyTo, at, direct,"
                   + " via]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String sender;
        private @Nullable String account;
        private @Nullable List<String> to;
        private @Nullable String body;
        private @Nullable Boolean helpers;
        private @Nullable Boolean all;
        private @Nullable String eventId;
        private @Nullable String replyTo;
        private @Nullable String at;
        private @Nullable Boolean direct;
        private @Nullable String via;

        private Builder() {}

        /**
         * Sets sender.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder sender(final String value) {
            this.sender = value;
            return this;
        }

        /**
         * Sets account.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder account(final @Nullable String value) {
            this.account = value;
            return this;
        }

        /**
         * Sets to.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder to(final @Nullable List<String> value) {
            this.to = value;
            return this;
        }

        /**
         * Sets body.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder body(final String value) {
            this.body = value;
            return this;
        }

        /**
         * Sets helpers.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder helpers(final @Nullable Boolean value) {
            this.helpers = value;
            return this;
        }

        /**
         * Sets all.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder all(final @Nullable Boolean value) {
            this.all = value;
            return this;
        }

        /**
         * Sets eventId.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder eventId(final @Nullable String value) {
            this.eventId = value;
            return this;
        }

        /**
         * Sets replyTo.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder replyTo(final @Nullable String value) {
            this.replyTo = value;
            return this;
        }

        /**
         * Sets at.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder at(final @Nullable String value) {
            this.at = value;
            return this;
        }

        /**
         * Sets direct.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder direct(final @Nullable Boolean value) {
            this.direct = value;
            return this;
        }

        /**
         * Sets via.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder via(final @Nullable String value) {
            this.via = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PersonsWords build() {
            return new PersonsWords(
                    Objects.requireNonNull(this.sender, "sender"),
                    this.account,
                    this.to,
                    Objects.requireNonNull(this.body, "body"),
                    this.helpers,
                    this.all,
                    this.eventId,
                    this.replyTo,
                    this.at,
                    this.direct,
                    this.via);
        }
    }
}
