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
 * The answer of ReadHeld.
 *
 * @param outcome FOUND, NO_SUCH_MESSAGE or AMBIGUOUS.
 * @param standing held, refused-by-filter, refused-by-porelo, refused-by-person or unchecked, or
 *     "". What Release can do with it follows from this: held, refused-by-filter and
 *     refused-by-porelo can be sent, the other two never.
 * @param message The file, or "".
 * @param id The message id, or "".
 * @param role ROLE_USER when a person wrote it, ROLE_AGENT when a task did, or "".
 * @param peer The peer it was going to or came from, or "".
 * @param kind question, answer, status, review-request or handover, or "".
 * @param at When this host first recorded it, RFC 3339, or "".
 * @param text Its parts, in order, exactly as written: render them as text and never interpret them
 *     - no markup, no link resolved, nothing fetched. A part that is not text is named by its media
 *     type.
 * @param reason Why it is held; where the cause is filter, the filter's whole answer, unchanged,
 *     while it is still there.
 * @param cause What holds it, or "".
 * @param explanations Why it waits, for a person. Where the cause is filter, one for each finding
 *     of the filter's that has a summary, in the order found, the same ruleId and summary once; the
 *     others, as for a known test value, stand only in the reason. Where no finding has one or the
 *     filter's answer is no longer there, a single one of Porelo's says so. For any other cause it
 *     is a single one of Porelo's. Empty only when the message waits for nobody or was not found.
 * @param direction "out" when this task was sending it, "in" when it was reaching this task - an
 *     external peer's message is held on its way in, before any agent sees it. "" for a message
 *     held before the record kept directions.
 * @param mark This machine's verdict on its sender when it held it, as TalkEvent.mark: "unsigned",
 *     "unverified" or "". Shown with the release action; never read from the message. Absent from a
 *     daemon before this field. An open set: today "unsigned", "unverified" or "". A reader shows a
 *     value it does not know as given, never as trusted.
 */
public record ReadHeldAnswer(
        String outcome,
        String standing,
        String message,
        String id,
        String role,
        String peer,
        String kind,
        String at,
        List<String> text,
        String reason,
        String cause,
        List<HeldExplanation> explanations,
        String direction,
        @Nullable String mark)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<ReadHeldAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String outcome = members_.required("outcome", Shapes.TEXT);
                        final String standing = members_.required("standing", Shapes.TEXT);
                        final String message = members_.required("message", Shapes.TEXT);
                        final String id = members_.required("id", Shapes.TEXT);
                        final String role = members_.required("role", Shapes.TEXT);
                        final String peer = members_.required("peer", Shapes.TEXT);
                        final String kind = members_.required("kind", Shapes.TEXT);
                        final String at = members_.required("at", Shapes.TEXT);
                        final List<String> text =
                                members_.required("text", Shapes.list(Shapes.TEXT));
                        final String reason = members_.required("reason", Shapes.TEXT);
                        final String cause = members_.required("cause", Shapes.TEXT);
                        final List<HeldExplanation> explanations =
                                members_.required(
                                        "explanations", Shapes.list(HeldExplanation.SHAPE));
                        final String direction = members_.required("direction", Shapes.TEXT);
                        final String mark = members_.optional("mark", Shapes.TEXT);
                        if (!members_.sound()
                                || outcome == null
                                || standing == null
                                || message == null
                                || id == null
                                || role == null
                                || peer == null
                                || kind == null
                                || at == null
                                || text == null
                                || reason == null
                                || cause == null
                                || explanations == null
                                || direction == null) {
                            return null;
                        }
                        return new ReadHeldAnswer(
                                outcome,
                                standing,
                                message,
                                id,
                                role,
                                peer,
                                kind,
                                at,
                                text,
                                reason,
                                cause,
                                explanations,
                                direction,
                                mark);
                    });

    /** Refuses a missing member and copies the lists. */
    public ReadHeldAnswer {
        Objects.requireNonNull(outcome, "outcome");
        Objects.requireNonNull(standing, "standing");
        Objects.requireNonNull(message, "message");
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(role, "role");
        Objects.requireNonNull(peer, "peer");
        Objects.requireNonNull(kind, "kind");
        Objects.requireNonNull(at, "at");
        text = List.copyOf(text);
        Objects.requireNonNull(reason, "reason");
        Objects.requireNonNull(cause, "cause");
        explanations = List.copyOf(explanations);
        Objects.requireNonNull(direction, "direction");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ReadHeldAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("outcome", this.outcome);
        document.put("standing", this.standing);
        document.put("message", this.message);
        document.put("id", this.id);
        document.put("role", this.role);
        document.put("peer", this.peer);
        document.put("kind", this.kind);
        document.put("at", this.at);
        document.put("text", this.text);
        document.put("reason", this.reason);
        document.put("cause", this.cause);
        document.put("explanations", Shapes.each(this.explanations, each1 -> each1.toDocument()));
        document.put("direction", this.direction);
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
                .outcome(this.outcome)
                .standing(this.standing)
                .message(this.message)
                .id(this.id)
                .role(this.role)
                .peer(this.peer)
                .kind(this.kind)
                .at(this.at)
                .text(this.text)
                .reason(this.reason)
                .cause(this.cause)
                .explanations(this.explanations)
                .direction(this.direction)
                .mark(this.mark);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ReadHeldAnswer[outcome, standing, message, id, role, peer, kind, at, text, reason,"
                   + " cause, explanations, direction, mark]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String outcome;
        private @Nullable String standing;
        private @Nullable String message;
        private @Nullable String id;
        private @Nullable String role;
        private @Nullable String peer;
        private @Nullable String kind;
        private @Nullable String at;
        private @Nullable List<String> text;
        private @Nullable String reason;
        private @Nullable String cause;
        private @Nullable List<HeldExplanation> explanations;
        private @Nullable String direction;
        private @Nullable String mark;

        private Builder() {}

        /**
         * Sets outcome.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder outcome(final String value) {
            this.outcome = value;
            return this;
        }

        /**
         * Sets standing.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder standing(final String value) {
            this.standing = value;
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
         * Sets role.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder role(final String value) {
            this.role = value;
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
         * Sets text.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder text(final List<String> value) {
            this.text = value;
            return this;
        }

        /**
         * Sets reason.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder reason(final String value) {
            this.reason = value;
            return this;
        }

        /**
         * Sets cause.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder cause(final String value) {
            this.cause = value;
            return this;
        }

        /**
         * Sets explanations.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder explanations(final List<HeldExplanation> value) {
            this.explanations = value;
            return this;
        }

        /**
         * Sets direction.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder direction(final String value) {
            this.direction = value;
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
        public ReadHeldAnswer build() {
            return new ReadHeldAnswer(
                    Objects.requireNonNull(this.outcome, "outcome"),
                    Objects.requireNonNull(this.standing, "standing"),
                    Objects.requireNonNull(this.message, "message"),
                    Objects.requireNonNull(this.id, "id"),
                    Objects.requireNonNull(this.role, "role"),
                    Objects.requireNonNull(this.peer, "peer"),
                    Objects.requireNonNull(this.kind, "kind"),
                    Objects.requireNonNull(this.at, "at"),
                    Objects.requireNonNull(this.text, "text"),
                    Objects.requireNonNull(this.reason, "reason"),
                    Objects.requireNonNull(this.cause, "cause"),
                    Objects.requireNonNull(this.explanations, "explanations"),
                    Objects.requireNonNull(this.direction, "direction"),
                    this.mark);
        }
    }
}
