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
 * What happened to one message of a task's mailbox.
 *
 * @param task Container name of the task whose mailbox this is about.
 * @param at When it happened, RFC 3339.
 * @param event taken, queued, sent, deferred, held, delivered, duplicate, refused (by a person),
 *     overridden (delivered by a person although the filter refused it) or read (what the task sent
 *     was read where it went, as a transport that confirms reading says; detail gives when).
 * @param message The message's file name.
 * @param id Its message id, or "" when none could be read.
 * @param peer The peer it was going to or came from, or "".
 * @param detail Why, for the events that have a why. "" otherwise.
 * @param mark This machine's own verdict on who sent it: "unsigned" when no certified key of a task
 *     signed it - one that arrived without a believed signature, or one its own task had no key to
 *     sign - "unverified" when its key is believed and nothing here verified the sending task's
 *     project, "" otherwise. Read from what the pass checked, never from the message; a sender that
 *     leaves a mark out is not certified by that. Absent from a daemon before this field. An open
 *     set: today "unsigned", "unverified" or "". A reader shows a value it does not know as given,
 *     never as trusted.
 */
public record TalkEvent(
        String task,
        String at,
        String event,
        String message,
        String id,
        String peer,
        String detail,
        @Nullable String mark)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<TalkEvent> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String task = members_.required("task", Shapes.TEXT);
                        final String at = members_.required("at", Shapes.TEXT);
                        final String event = members_.required("event", Shapes.TEXT);
                        final String message = members_.required("message", Shapes.TEXT);
                        final String id = members_.required("id", Shapes.TEXT);
                        final String peer = members_.required("peer", Shapes.TEXT);
                        final String detail = members_.required("detail", Shapes.TEXT);
                        final String mark = members_.optional("mark", Shapes.TEXT);
                        if (!members_.sound()
                                || task == null
                                || at == null
                                || event == null
                                || message == null
                                || id == null
                                || peer == null
                                || detail == null) {
                            return null;
                        }
                        return new TalkEvent(task, at, event, message, id, peer, detail, mark);
                    });

    /** Refuses a missing member and copies the lists. */
    public TalkEvent {
        Objects.requireNonNull(task, "task");
        Objects.requireNonNull(at, "at");
        Objects.requireNonNull(event, "event");
        Objects.requireNonNull(message, "message");
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(peer, "peer");
        Objects.requireNonNull(detail, "detail");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<TalkEvent> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("task", this.task);
        document.put("at", this.at);
        document.put("event", this.event);
        document.put("message", this.message);
        document.put("id", this.id);
        document.put("peer", this.peer);
        document.put("detail", this.detail);
        if (this.mark != null) {
            document.put("mark", this.mark);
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
                .task(this.task)
                .at(this.at)
                .event(this.event)
                .message(this.message)
                .id(this.id)
                .peer(this.peer)
                .detail(this.detail)
                .mark(this.mark);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "TalkEvent[task, at, event, message, id, peer, detail, mark]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String task;
        private @Nullable String at;
        private @Nullable String event;
        private @Nullable String message;
        private @Nullable String id;
        private @Nullable String peer;
        private @Nullable String detail;
        private @Nullable String mark;

        private Builder() {}

        /**
         * Sets task.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder task(final String value) {
            this.task = value;
            return this;
        }

        /**
         * Sets at.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder at(final String value) {
            this.at = value;
            return this;
        }

        /**
         * Sets event.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder event(final String value) {
            this.event = value;
            return this;
        }

        /**
         * Sets message.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder message(final String value) {
            this.message = value;
            return this;
        }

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
         * Sets peer.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder peer(final String value) {
            this.peer = value;
            return this;
        }

        /**
         * Sets detail.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder detail(final String value) {
            this.detail = value;
            return this;
        }

        /**
         * Sets mark.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder mark(final @Nullable String value) {
            this.mark = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public TalkEvent build() {
            return new TalkEvent(
                    Objects.requireNonNull(this.task, "task"),
                    Objects.requireNonNull(this.at, "at"),
                    Objects.requireNonNull(this.event, "event"),
                    Objects.requireNonNull(this.message, "message"),
                    Objects.requireNonNull(this.id, "id"),
                    Objects.requireNonNull(this.peer, "peer"),
                    Objects.requireNonNull(this.detail, "detail"),
                    this.mark);
        }
    }
}
