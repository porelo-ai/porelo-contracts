package org.fuin.porelo.contracts.planner;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * What a store could not read in a story or an issue it still shows. A warning about the item's
 * state, parent, blockers, id, kind, worker or risk, but for ParentArchived and PreAnalysisMissing,
 * holds it back, and every issue under it at any depth: no work starts on them, no edit changes
 * them or adds them to a story or as a blocker or takes them out, and no move names them. A warning
 * about the state alone still lets the item move, since a move into a state of the workflow sets it
 * right, and lets each issue under it move too; so does the correction a store offers for it.
 * ClosedUnderOpenState and ParentArchived hold work alone, on the issue and on every issue under
 * it: an edit and a move may still name them.
 *
 * @param kind An open name of what is wrong; a window shows a kind it does not know as any other.
 *     Known kinds are StateOutsideWorkflow, NoState, NoPriority, IdTwice, ParentOutsideProject,
 *     ParentArchived, BlockerOutsideProject, IssueOutsideProject, WrongParent, BodyNotSectioned,
 *     StoryOutsideOwnRepository, ParentInOtherRepository, BlockedByStory, ParentCircle,
 *     SubIssueOfSubIssue, PastOnePage, DependsOnUnplaced, UnknownWorker, UnknownRisk,
 *     StoryUnderIssue, AlsoNeedsNotOnBoard, BodyTooLong, UnknownSize, UnknownPriority,
 *     UnreadableNumber, IssueBehindStory, UnknownLabel, ClosedUnderOpenState, OpenUnderClosedState,
 *     PreAnalysisMissing. ClosedUnderOpenState is an issue's that its tracker has closed while its
 *     state is an open one of the workflow: it is shown in that state and no work starts on it.
 *     OpenUnderClosedState is an issue's that its tracker has open while its state is a closed one:
 *     it is shown in that state, counts as done and holds nothing back. Either is repaired by a
 *     move of the issue: into another state, which leaves an issue closed under an open state
 *     closed unless that state is a closed one, or into the state it shows, which reopens or closes
 *     it on the tracker. ParentArchived is an issue's whose parent, a story or an issue, is
 *     archived on the tracker and so not shown: the issue is shown without it and no work starts on
 *     it, while an edit and a move may still name it. IssueBehindStory is a story's: its words name
 *     each of its issues that stands before the state its issues give it, such as an issue in Idea
 *     in a story being implemented; it holds nothing back. UnknownLabel is a local item's whose
 *     file names a label outside the topic labels, as a hand edit of the file may; the label is
 *     shown and kept, and it holds nothing back. PreAnalysisMissing is a story's with no issue left
 *     to it that was set at the tracker itself to a state after the pre-analysis and before
 *     building: it holds neither work nor change back and offers no correction.
 * @param text Words saying what is wrong, for a tooltip, shown as plain text. They are fixed but
 *     for the places a store names: where a store sets nothing right itself, they name where the
 *     item is kept, so the person sets it right by hand there.
 * @param holds Whether the planner holds back work on the item for this warning: no work starts on
 *     it, nor on any issue under it. Every warning that holds a move and an edit holds work too;
 *     ClosedUnderOpenState and ParentArchived hold work alone. Since kinds are open, a window tells
 *     by this field which warning holds work.
 * @param holdsChange Whether the planner holds back the item's moves and edits for this warning:
 *     neither an edit nor a move names it, but for a move out of a state the workflow does not
 *     know. A warning that holds work but not change, ClosedUnderOpenState or ParentArchived,
 *     leaves an edit and a move of its issue taken; for ClosedUnderOpenState a move into the state
 *     it shows is the repair. OpenUnderClosedState holds neither. Since kinds are open, a window
 *     tells by this field which warning holds a change.
 * @param correction The one change the store offers to set the warning right, or null when it
 *     offers none: the store decides it when it reads the board, and offers none while another
 *     warning holds the item back. A tracker's store offers a Move for an issue's
 *     StateOutsideWorkflow, and a Priority for a story's NoPriority and UnknownPriority with the
 *     priorities the board offers in `priorities`; none when that is empty.
 */
public record ItemWarning(
        String kind,
        String text,
        boolean holds,
        boolean holdsChange,
        @Nullable Correction correction)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<ItemWarning> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String kind = members_.required("kind", Shapes.TEXT);
                        final String text = members_.required("text", Shapes.TEXT);
                        final Boolean holds = members_.required("holds", Shapes.TRUTH);
                        final Boolean holdsChange = members_.required("holdsChange", Shapes.TRUTH);
                        final Correction correction =
                                members_.nullable("correction", Correction.SHAPE);
                        if (!members_.sound()
                                || kind == null
                                || text == null
                                || holds == null
                                || holdsChange == null) {
                            return null;
                        }
                        return new ItemWarning(kind, text, holds, holdsChange, correction);
                    });

    /** Refuses a missing member and copies the lists. */
    public ItemWarning {
        Objects.requireNonNull(kind, "kind");
        Objects.requireNonNull(text, "text");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ItemWarning> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("kind", this.kind);
        document.put("text", this.text);
        document.put("holds", this.holds);
        document.put("holdsChange", this.holdsChange);
        document.put("correction", this.correction == null ? null : this.correction.toDocument());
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
                .kind(this.kind)
                .text(this.text)
                .holds(this.holds)
                .holdsChange(this.holdsChange)
                .correction(this.correction);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ItemWarning[kind, text, holds, holdsChange, correction]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String kind;
        private @Nullable String text;
        private @Nullable Boolean holds;
        private @Nullable Boolean holdsChange;
        private @Nullable Correction correction;

        private Builder() {}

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
         * Sets holds.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder holds(final boolean value) {
            this.holds = value;
            return this;
        }

        /**
         * Sets holdsChange.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder holdsChange(final boolean value) {
            this.holdsChange = value;
            return this;
        }

        /**
         * Sets correction.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder correction(final @Nullable Correction value) {
            this.correction = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ItemWarning build() {
            return new ItemWarning(
                    Objects.requireNonNull(this.kind, "kind"),
                    Objects.requireNonNull(this.text, "text"),
                    Objects.requireNonNull(this.holds, "holds"),
                    Objects.requireNonNull(this.holdsChange, "holdsChange"),
                    this.correction);
        }
    }
}
