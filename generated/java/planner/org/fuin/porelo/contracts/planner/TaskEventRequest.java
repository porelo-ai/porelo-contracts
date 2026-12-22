package org.fuin.porelo.contracts.planner;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.DraftReading;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * container is required for every event but REFUSED and forbidden for it, since Porelo started
 * none; ended is required only for ENDED and forbidden for the others; landed, with at least one
 * entry, is required only for LANDED and forbidden for the others, whose end carries its own;
 * refusal is required only for REFUSED and forbidden for the others.
 *
 * @param offer The member offer.
 * @param event The member event.
 * @param container The member container.
 * @param machine The machine's name as the person sees it, 1 to 128 Unicode code points (not UTF-16
 *     code units), without control characters or line breaks. Kept and answered back verbatim,
 *     never used as a path, a file name or a URL.
 * @param ended The member ended.
 * @param landed The member landed.
 * @param refusal What a Start was refused with, kept as given; the planner judges no name of
 *     Porelo's. The planner's own refusal of an offer it does not start is named
 *     NotStartedByPlanner, with the right or the reason in `detail`.
 */
public record TaskEventRequest(
        String offer,
        TaskEventKind event,
        @Nullable String container,
        String machine,
        @Nullable TaskEnded ended,
        @Nullable List<Landing> landed,
        @Nullable TaskRefusal refusal)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<TaskEventRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String offer = members_.required("offer", Shapes.TEXT);
                        final TaskEventKind event =
                                members_.required("event", Shapes.word(TaskEventKind::of));
                        final String container = members_.optional("container", Shapes.TEXT);
                        final String machine = members_.required("machine", Shapes.TEXT);
                        final TaskEnded ended = members_.optional("ended", TaskEnded.SHAPE);
                        final List<Landing> landed =
                                members_.optional("landed", Shapes.list(Landing.SHAPE));
                        final TaskRefusal refusal = members_.optional("refusal", TaskRefusal.SHAPE);
                        if (!members_.sound()
                                || offer == null
                                || event == null
                                || machine == null) {
                            return null;
                        }
                        return new TaskEventRequest(
                                offer, event, container, machine, ended, landed, refusal);
                    });

    /** Refuses a missing member and copies the lists. */
    public TaskEventRequest {
        Objects.requireNonNull(offer, "offer");
        Objects.requireNonNull(event, "event");
        Objects.requireNonNull(machine, "machine");
        landed = landed == null ? null : List.copyOf(landed);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<TaskEventRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    /**
     * Reads what can be read of a document already parsed.
     *
     * @param document What Json parsed.
     * @return The draft and every fault, the same as {@link #read} gives.
     */
    public static DraftReading<Draft> readDraft(final @Nullable Object document) {
        return Shapes.readDraft(Draft.SHAPE, Draft.EMPTY, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("offer", this.offer);
        document.put("event", this.event.text());
        if (this.container != null) {
            document.put("container", this.container);
        }
        document.put("machine", this.machine);
        if (this.ended != null) {
            document.put("ended", this.ended.toDocument());
        }
        if (this.landed != null) {
            document.put("landed", Shapes.each(this.landed, each1 -> each1.toDocument()));
        }
        if (this.refusal != null) {
            document.put("refusal", this.refusal.toDocument());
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
                .offer(this.offer)
                .event(this.event)
                .container(this.container)
                .machine(this.machine)
                .ended(this.ended)
                .landed(this.landed)
                .refusal(this.refusal);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "TaskEventRequest[offer, event, container, machine, ended, landed, refusal]";
    }

    /**
     * What could be read; a member is absent when it was missing or unreadable, and the faults say
     * which.
     *
     * @param offer As {@link TaskEventRequest#offer}.
     * @param event As {@link TaskEventRequest#event}.
     * @param container As {@link TaskEventRequest#container}.
     * @param machine As {@link TaskEventRequest#machine}.
     * @param ended As {@link TaskEventRequest#ended}.
     * @param landed As {@link TaskEventRequest#landed}.
     * @param refusal As {@link TaskEventRequest#refusal}.
     */
    public record Draft(
            @Nullable String offer,
            @Nullable TaskEventKind event,
            @Nullable String container,
            @Nullable String machine,
            TaskEnded.@Nullable Draft ended,
            @Nullable List<Landing.@Nullable Draft> landed,
            TaskRefusal.@Nullable Draft refusal) {

        /** How it is read. */
        public static final Shape<Draft> SHAPE =
                Shapes.object(
                        members_ ->
                                new Draft(
                                        members_.required("offer", Shapes.TEXT),
                                        members_.required("event", Shapes.word(TaskEventKind::of)),
                                        members_.optional("container", Shapes.TEXT),
                                        members_.required("machine", Shapes.TEXT),
                                        members_.optional("ended", TaskEnded.Draft.SHAPE),
                                        members_.optional(
                                                "landed", Shapes.draftList(Landing.Draft.SHAPE)),
                                        members_.optional("refusal", TaskRefusal.Draft.SHAPE)));

        /** The draft with nothing in it. */
        public static final Draft EMPTY = new Draft(null, null, null, null, null, null, null);

        /** Names the members, never a value. */
        @Override
        public String toString() {
            return "TaskEventRequest.Draft[offer, event, container, machine, ended, landed,"
                       + " refusal]";
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String offer;
        private @Nullable TaskEventKind event;
        private @Nullable String container;
        private @Nullable String machine;
        private @Nullable TaskEnded ended;
        private @Nullable List<Landing> landed;
        private @Nullable TaskRefusal refusal;

        private Builder() {}

        /**
         * Sets offer.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder offer(final String value) {
            this.offer = value;
            return this;
        }

        /**
         * Sets event.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder event(final TaskEventKind value) {
            this.event = value;
            return this;
        }

        /**
         * Sets container.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder container(final @Nullable String value) {
            this.container = value;
            return this;
        }

        /**
         * Sets machine.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder machine(final String value) {
            this.machine = value;
            return this;
        }

        /**
         * Sets ended.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder ended(final @Nullable TaskEnded value) {
            this.ended = value;
            return this;
        }

        /**
         * Sets landed.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder landed(final @Nullable List<Landing> value) {
            this.landed = value;
            return this;
        }

        /**
         * Sets refusal.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder refusal(final @Nullable TaskRefusal value) {
            this.refusal = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public TaskEventRequest build() {
            return new TaskEventRequest(
                    Objects.requireNonNull(this.offer, "offer"),
                    Objects.requireNonNull(this.event, "event"),
                    this.container,
                    Objects.requireNonNull(this.machine, "machine"),
                    this.ended,
                    this.landed,
                    this.refusal);
        }
    }
}
