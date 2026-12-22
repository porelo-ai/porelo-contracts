package org.fuin.porelo.contracts.planner;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.DraftReading;
import org.fuin.porelo.contracts.base.Given;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * An issue's title and named parts to write, with the versions seen; its target is the issue. A
 * member left out stays as it is, null removes a part where the issue may be without it, and no
 * other member is taken.
 *
 * @param requestKey The caller's own key of this save, drawn once for it, such as a random UUID.
 *     The same key with the same content answers as the first call did and makes nothing new, also
 *     after the planner restarted; a repeat while the first call still runs waits for it. So a save
 *     that was queued and then refused needs a new key to be sent anew: its old key answers that it
 *     was queued, and sends nothing. A call itself refused with nothing written frees its key. The
 *     same key with other content, or from another caller, is refused as RequestKeyReused and
 *     writes nothing; `confirm` is content. So is a key whose save is no longer kept: the board is
 *     read before anything is sent again. `GET /projects/{project}/saves/{save}` takes the key in
 *     place of the save's id. The key stays with the planner and is written into no issue. The
 *     newest 1000 ended saves of a project are kept; in a project without an adapter they are kept
 *     only until the planner stops.
 * @param title One line without control characters; the spaces around it are dropped. At most 256
 *     characters, as a forge takes an issue's title.
 * @param covers The first paragraph, which says what the issue covers; one paragraph, never
 *     removed.
 * @param whyThisSize The paragraph after the lead Why this size; one paragraph; null removes it.
 * @param whatMustBeTrue What must be true, never removed: one paragraph is written after the lead
 *     What must be true, a text of several paragraphs as the section What must be true.
 * @param plan The section Plan; null removes it.
 * @param acceptance The section Acceptance; null removes it.
 * @param openQuestions The section Open questions; null removes it.
 * @param toBeChecked The section To be checked; null removes it.
 * @param findings The section Findings; null removes it.
 * @param sections The sections under a heading of the person's own, each written or removed by its
 *     heading, in this order; a heading is named once. A rename is checked against the body read
 *     before any of the edits.
 * @param paragraphs Loose paragraphs above the first section, with no lead and excluding the first
 *     covers paragraph. Each text must match exactly one original paragraph as read, including its
 *     line endings (CRLF in a CRLF body) and spaces; each is named once. Replacements are applied
 *     at their original positions before the named parts.
 * @param labels The topic labels an item carries after the write, each at most once: a topic label
 *     named is put on, one left out is taken off, and a label outside the topic labels that the
 *     item carries already stays as it is. A name outside the topic labels is refused, as
 *     LabelNotAllowed on an edit and as IssueNotAllowed (field labels) on a new issue, and so is a
 *     name given twice (EditNotAllowed or IssueNotAllowed, field labels).
 * @param seen The versions the person saw, by item id: the edit basis a write is checked against.
 *     The planner determines the write's targets, the items whose own stored state it changes, each
 *     request schema naming them; a target whose version here differs from the one it stands at is
 *     refused (ItemChanged), and a target without an entry is refused (BasisIncomplete), never
 *     taken as one not to check. An entry for an item that is no target is not checked, so a window
 *     may send the version of every item it showed. Always present; `{}` for a write without
 *     targets. At most 2000 entries, so the check of one write never holds an unbounded map: the
 *     most targets a write can name, a full batch of moves each carrying its story's issues, is far
 *     larger, while a window sends the versions of the items it acts on; an object of more entries
 *     is refused like one that names no versions.
 * @param confirm Whether the caller confirms the lines the write adds or changes that name who
 *     asked for them; without it such a line refuses the write (TextNeedsConfirm). A dated line is
 *     refused either way (TextDated).
 */
public record IssueTextRequest(
        @Nullable String requestKey,
        @Nullable String title,
        @Nullable String covers,
        @Nullable Given<String> whyThisSize,
        @Nullable String whatMustBeTrue,
        @Nullable Given<String> plan,
        @Nullable Given<String> acceptance,
        @Nullable Given<String> openQuestions,
        @Nullable Given<String> toBeChecked,
        @Nullable Given<String> findings,
        @Nullable List<OwnSectionEdit> sections,
        @Nullable List<ParagraphEdit> paragraphs,
        @Nullable List<TopicLabel> labels,
        Map<String, String> seen,
        @Nullable Boolean confirm)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<IssueTextRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String requestKey = members_.optional("requestKey", Shapes.TEXT);
                        final String title = members_.optional("title", Shapes.TEXT);
                        final String covers = members_.optional("covers", Shapes.TEXT);
                        final Given<String> whyThisSize =
                                members_.given("whyThisSize", Shapes.TEXT);
                        final String whatMustBeTrue =
                                members_.optional("whatMustBeTrue", Shapes.TEXT);
                        final Given<String> plan = members_.given("plan", Shapes.TEXT);
                        final Given<String> acceptance = members_.given("acceptance", Shapes.TEXT);
                        final Given<String> openQuestions =
                                members_.given("openQuestions", Shapes.TEXT);
                        final Given<String> toBeChecked =
                                members_.given("toBeChecked", Shapes.TEXT);
                        final Given<String> findings = members_.given("findings", Shapes.TEXT);
                        final List<OwnSectionEdit> sections =
                                members_.optional("sections", Shapes.list(OwnSectionEdit.SHAPE));
                        final List<ParagraphEdit> paragraphs =
                                members_.optional("paragraphs", Shapes.list(ParagraphEdit.SHAPE));
                        final List<TopicLabel> labels =
                                members_.optional(
                                        "labels", Shapes.list(Shapes.word(TopicLabel::of)));
                        final Map<String, String> seen =
                                members_.required("seen", Shapes.map(Shapes.TEXT));
                        final Boolean confirm = members_.optional("confirm", Shapes.TRUTH);
                        if (!members_.sound() || seen == null) {
                            return null;
                        }
                        return new IssueTextRequest(
                                requestKey,
                                title,
                                covers,
                                whyThisSize,
                                whatMustBeTrue,
                                plan,
                                acceptance,
                                openQuestions,
                                toBeChecked,
                                findings,
                                sections,
                                paragraphs,
                                labels,
                                seen,
                                confirm);
                    });

    /** Refuses a missing member and copies the lists. */
    public IssueTextRequest {
        sections = sections == null ? null : List.copyOf(sections);
        paragraphs = paragraphs == null ? null : List.copyOf(paragraphs);
        labels = labels == null ? null : List.copyOf(labels);
        seen = Shapes.copy(seen);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<IssueTextRequest> read(final @Nullable Object document) {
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
        if (this.requestKey != null) {
            document.put("requestKey", this.requestKey);
        }
        if (this.title != null) {
            document.put("title", this.title);
        }
        if (this.covers != null) {
            document.put("covers", this.covers);
        }
        if (this.whyThisSize != null) {
            document.put("whyThisSize", Shapes.given(this.whyThisSize, each0 -> each0));
        }
        if (this.whatMustBeTrue != null) {
            document.put("whatMustBeTrue", this.whatMustBeTrue);
        }
        if (this.plan != null) {
            document.put("plan", Shapes.given(this.plan, each0 -> each0));
        }
        if (this.acceptance != null) {
            document.put("acceptance", Shapes.given(this.acceptance, each0 -> each0));
        }
        if (this.openQuestions != null) {
            document.put("openQuestions", Shapes.given(this.openQuestions, each0 -> each0));
        }
        if (this.toBeChecked != null) {
            document.put("toBeChecked", Shapes.given(this.toBeChecked, each0 -> each0));
        }
        if (this.findings != null) {
            document.put("findings", Shapes.given(this.findings, each0 -> each0));
        }
        if (this.sections != null) {
            document.put("sections", Shapes.each(this.sections, each1 -> each1.toDocument()));
        }
        if (this.paragraphs != null) {
            document.put("paragraphs", Shapes.each(this.paragraphs, each1 -> each1.toDocument()));
        }
        if (this.labels != null) {
            document.put("labels", Shapes.each(this.labels, each1 -> each1.text()));
        }
        document.put("seen", this.seen);
        if (this.confirm != null) {
            document.put("confirm", this.confirm);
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
                .requestKey(this.requestKey)
                .title(this.title)
                .covers(this.covers)
                .whyThisSize(this.whyThisSize)
                .whatMustBeTrue(this.whatMustBeTrue)
                .plan(this.plan)
                .acceptance(this.acceptance)
                .openQuestions(this.openQuestions)
                .toBeChecked(this.toBeChecked)
                .findings(this.findings)
                .sections(this.sections)
                .paragraphs(this.paragraphs)
                .labels(this.labels)
                .seen(this.seen)
                .confirm(this.confirm);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "IssueTextRequest[requestKey, title, covers, whyThisSize, whatMustBeTrue, plan,"
                   + " acceptance, openQuestions, toBeChecked, findings, sections, paragraphs,"
                   + " labels, seen, confirm]";
    }

    /**
     * What could be read; a member is absent when it was missing or unreadable, and the faults say
     * which.
     *
     * @param requestKey As {@link IssueTextRequest#requestKey}.
     * @param title As {@link IssueTextRequest#title}.
     * @param covers As {@link IssueTextRequest#covers}.
     * @param whyThisSize As {@link IssueTextRequest#whyThisSize}.
     * @param whatMustBeTrue As {@link IssueTextRequest#whatMustBeTrue}.
     * @param plan As {@link IssueTextRequest#plan}.
     * @param acceptance As {@link IssueTextRequest#acceptance}.
     * @param openQuestions As {@link IssueTextRequest#openQuestions}.
     * @param toBeChecked As {@link IssueTextRequest#toBeChecked}.
     * @param findings As {@link IssueTextRequest#findings}.
     * @param sections As {@link IssueTextRequest#sections}.
     * @param paragraphs As {@link IssueTextRequest#paragraphs}.
     * @param labels As {@link IssueTextRequest#labels}.
     * @param seen As {@link IssueTextRequest#seen}.
     * @param confirm As {@link IssueTextRequest#confirm}.
     */
    public record Draft(
            @Nullable String requestKey,
            @Nullable String title,
            @Nullable String covers,
            @Nullable Given<String> whyThisSize,
            @Nullable String whatMustBeTrue,
            @Nullable Given<String> plan,
            @Nullable Given<String> acceptance,
            @Nullable Given<String> openQuestions,
            @Nullable Given<String> toBeChecked,
            @Nullable Given<String> findings,
            @Nullable List<OwnSectionEdit.@Nullable Draft> sections,
            @Nullable List<ParagraphEdit.@Nullable Draft> paragraphs,
            @Nullable List<@Nullable TopicLabel> labels,
            @Nullable Map<String, @Nullable String> seen,
            @Nullable Boolean confirm) {

        /** How it is read. */
        public static final Shape<Draft> SHAPE =
                Shapes.object(
                        members_ ->
                                new Draft(
                                        members_.optional("requestKey", Shapes.TEXT),
                                        members_.optional("title", Shapes.TEXT),
                                        members_.optional("covers", Shapes.TEXT),
                                        members_.given("whyThisSize", Shapes.TEXT),
                                        members_.optional("whatMustBeTrue", Shapes.TEXT),
                                        members_.given("plan", Shapes.TEXT),
                                        members_.given("acceptance", Shapes.TEXT),
                                        members_.given("openQuestions", Shapes.TEXT),
                                        members_.given("toBeChecked", Shapes.TEXT),
                                        members_.given("findings", Shapes.TEXT),
                                        members_.optional(
                                                "sections",
                                                Shapes.draftList(OwnSectionEdit.Draft.SHAPE)),
                                        members_.optional(
                                                "paragraphs",
                                                Shapes.draftList(ParagraphEdit.Draft.SHAPE)),
                                        members_.optional(
                                                "labels",
                                                Shapes.draftList(Shapes.word(TopicLabel::of))),
                                        members_.required("seen", Shapes.draftMap(Shapes.TEXT)),
                                        members_.optional("confirm", Shapes.TRUTH)));

        /** The draft with nothing in it. */
        public static final Draft EMPTY =
                new Draft(
                        null, null, null, null, null, null, null, null, null, null, null, null,
                        null, null, null);

        /** Names the members, never a value. */
        @Override
        public String toString() {
            return "IssueTextRequest.Draft[requestKey, title, covers, whyThisSize, whatMustBeTrue,"
                       + " plan, acceptance, openQuestions, toBeChecked, findings, sections,"
                       + " paragraphs, labels, seen, confirm]";
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String requestKey;
        private @Nullable String title;
        private @Nullable String covers;
        private @Nullable Given<String> whyThisSize;
        private @Nullable String whatMustBeTrue;
        private @Nullable Given<String> plan;
        private @Nullable Given<String> acceptance;
        private @Nullable Given<String> openQuestions;
        private @Nullable Given<String> toBeChecked;
        private @Nullable Given<String> findings;
        private @Nullable List<OwnSectionEdit> sections;
        private @Nullable List<ParagraphEdit> paragraphs;
        private @Nullable List<TopicLabel> labels;
        private @Nullable Map<String, String> seen;
        private @Nullable Boolean confirm;

        private Builder() {}

        /**
         * Sets requestKey.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder requestKey(final @Nullable String value) {
            this.requestKey = value;
            return this;
        }

        /**
         * Sets title.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder title(final @Nullable String value) {
            this.title = value;
            return this;
        }

        /**
         * Sets covers.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder covers(final @Nullable String value) {
            this.covers = value;
            return this;
        }

        /**
         * Sets whyThisSize.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder whyThisSize(final @Nullable Given<String> value) {
            this.whyThisSize = value;
            return this;
        }

        /**
         * Sets whatMustBeTrue.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder whatMustBeTrue(final @Nullable String value) {
            this.whatMustBeTrue = value;
            return this;
        }

        /**
         * Sets plan.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder plan(final @Nullable Given<String> value) {
            this.plan = value;
            return this;
        }

        /**
         * Sets acceptance.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder acceptance(final @Nullable Given<String> value) {
            this.acceptance = value;
            return this;
        }

        /**
         * Sets openQuestions.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder openQuestions(final @Nullable Given<String> value) {
            this.openQuestions = value;
            return this;
        }

        /**
         * Sets toBeChecked.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder toBeChecked(final @Nullable Given<String> value) {
            this.toBeChecked = value;
            return this;
        }

        /**
         * Sets findings.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder findings(final @Nullable Given<String> value) {
            this.findings = value;
            return this;
        }

        /**
         * Sets sections.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder sections(final @Nullable List<OwnSectionEdit> value) {
            this.sections = value;
            return this;
        }

        /**
         * Sets paragraphs.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder paragraphs(final @Nullable List<ParagraphEdit> value) {
            this.paragraphs = value;
            return this;
        }

        /**
         * Sets labels.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder labels(final @Nullable List<TopicLabel> value) {
            this.labels = value;
            return this;
        }

        /**
         * Sets seen.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder seen(final Map<String, String> value) {
            this.seen = value;
            return this;
        }

        /**
         * Sets confirm.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder confirm(final @Nullable Boolean value) {
            this.confirm = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public IssueTextRequest build() {
            return new IssueTextRequest(
                    this.requestKey,
                    this.title,
                    this.covers,
                    this.whyThisSize,
                    this.whatMustBeTrue,
                    this.plan,
                    this.acceptance,
                    this.openQuestions,
                    this.toBeChecked,
                    this.findings,
                    this.sections,
                    this.paragraphs,
                    this.labels,
                    Objects.requireNonNull(this.seen, "seen"),
                    this.confirm);
        }
    }
}
