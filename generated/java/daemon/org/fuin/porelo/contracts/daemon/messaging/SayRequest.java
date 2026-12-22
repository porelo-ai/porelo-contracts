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
 * The request of Say.
 *
 * @param task Container name of the task.
 * @param peer Who it is addressed to.
 * @param kind question, answer, status, review-request or handover. Empty means question.
 * @param text What it says.
 * @param context The conversation it belongs to, or empty for a new one.
 */
public record SayRequest(
        String task, String peer, String kind, String text, @Nullable String context)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<SayRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String task = members_.required("task", Shapes.TEXT);
                        final String peer = members_.required("peer", Shapes.TEXT);
                        final String kind = members_.required("kind", Shapes.TEXT);
                        final String text = members_.required("text", Shapes.TEXT);
                        final String context = members_.optional("context", Shapes.TEXT);
                        if (!members_.sound()
                                || task == null
                                || peer == null
                                || kind == null
                                || text == null) {
                            return null;
                        }
                        return new SayRequest(task, peer, kind, text, context);
                    });

    /** Refuses a missing member and copies the lists. */
    public SayRequest {
        Objects.requireNonNull(task, "task");
        Objects.requireNonNull(peer, "peer");
        Objects.requireNonNull(kind, "kind");
        Objects.requireNonNull(text, "text");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<SayRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("task", this.task);
        document.put("peer", this.peer);
        document.put("kind", this.kind);
        document.put("text", this.text);
        if (this.context != null) {
            document.put("context", this.context);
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
                .peer(this.peer)
                .kind(this.kind)
                .text(this.text)
                .context(this.context);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "SayRequest[task, peer, kind, text, context]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String task;
        private @Nullable String peer;
        private @Nullable String kind;
        private @Nullable String text;
        private @Nullable String context;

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
         * Sets text.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder text(final String value) {
            this.text = value;
            return this;
        }

        /**
         * Sets context.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder context(final @Nullable String value) {
            this.context = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public SayRequest build() {
            return new SayRequest(
                    Objects.requireNonNull(this.task, "task"),
                    Objects.requireNonNull(this.peer, "peer"),
                    Objects.requireNonNull(this.kind, "kind"),
                    Objects.requireNonNull(this.text, "text"),
                    this.context);
        }
    }
}
