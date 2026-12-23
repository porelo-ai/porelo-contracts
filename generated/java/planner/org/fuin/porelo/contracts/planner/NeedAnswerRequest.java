package org.fuin.porelo.contracts.planner;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.DraftReading;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * An answer to one item.
 *
 * @param answer What a deputy may answer an item with. RETRY_START: the refused start is tried
 *     again. OFFER_REWORK: the rework is offered again; after ROUND_LIMIT it grants exactly one
 *     more reading. RETURN_TO_WORKING: the issue stands in its last working state still, and its
 *     work there is offered again; after UNPUSHED the same task goes on with the work it left, with
 *     every issue it worked, and after FAILED too the same task goes on where it left commits.
 *     LEAVE: the item is left to the person. A request holds it, so it is a closed list here.
 * @param reason Why, one line of words, kept in the plan's events.
 * @param seen The versions an answer is checked against, as getPlanWork gave them.
 */
public record NeedAnswerRequest(DeputyAnswer answer, String reason, NeedVersions seen)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<NeedAnswerRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final DeputyAnswer answer =
                                members_.required("answer", Shapes.word(DeputyAnswer::of));
                        final String reason = members_.required("reason", Shapes.TEXT);
                        final NeedVersions seen = members_.required("seen", NeedVersions.SHAPE);
                        if (!members_.sound() || answer == null || reason == null || seen == null) {
                            return null;
                        }
                        return new NeedAnswerRequest(answer, reason, seen);
                    });

    /** Refuses a missing member and copies the lists. */
    public NeedAnswerRequest {
        Objects.requireNonNull(answer, "answer");
        Objects.requireNonNull(reason, "reason");
        Objects.requireNonNull(seen, "seen");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<NeedAnswerRequest> read(final @Nullable Object document) {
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
        document.put("answer", this.answer.text());
        document.put("reason", this.reason);
        document.put("seen", this.seen.toDocument());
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
        return new Builder().answer(this.answer).reason(this.reason).seen(this.seen);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "NeedAnswerRequest[answer, reason, seen]";
    }

    /**
     * What could be read; a member is absent when it was missing or unreadable, and the faults say
     * which.
     *
     * @param answer As {@link NeedAnswerRequest#answer}.
     * @param reason As {@link NeedAnswerRequest#reason}.
     * @param seen As {@link NeedAnswerRequest#seen}.
     */
    public record Draft(
            @Nullable DeputyAnswer answer,
            @Nullable String reason,
            NeedVersions.@Nullable Draft seen) {

        /** How it is read. */
        public static final Shape<Draft> SHAPE =
                Shapes.object(
                        members_ ->
                                new Draft(
                                        members_.required("answer", Shapes.word(DeputyAnswer::of)),
                                        members_.required("reason", Shapes.TEXT),
                                        members_.required("seen", NeedVersions.Draft.SHAPE)));

        /** The draft with nothing in it. */
        public static final Draft EMPTY = new Draft(null, null, null);

        /** Names the members, never a value. */
        @Override
        public String toString() {
            return "NeedAnswerRequest.Draft[answer, reason, seen]";
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable DeputyAnswer answer;
        private @Nullable String reason;
        private @Nullable NeedVersions seen;

        private Builder() {}

        /**
         * Sets answer.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder answer(final DeputyAnswer value) {
            this.answer = value;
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
         * Sets seen.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder seen(final NeedVersions value) {
            this.seen = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public NeedAnswerRequest build() {
            return new NeedAnswerRequest(
                    Objects.requireNonNull(this.answer, "answer"),
                    Objects.requireNonNull(this.reason, "reason"),
                    Objects.requireNonNull(this.seen, "seen"));
        }
    }
}
