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
 * An idea a person wrote, with the versions seen; its target is the story named, if one is. No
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
 * @param repository The name of a project or a repository.
 * @param title One line without control characters; the spaces around it are dropped. At most 1,000
 *     characters; the tracker may take fewer.
 * @param mustBeTrue The paragraph the issue's file opens with.
 * @param size The member size.
 * @param estimateMinutes The new issue's estimate in minutes, written with it; none when it is left
 *     out. null is read as left out.
 * @param worker Who works the new issue; AGENT when it is left out.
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
 * @param proposedBy The name of the caller that proposed the idea, written into the new issue's
 *     text under what must be true; left out when the person did. An empty or malformed name is
 *     refused, never taken as none.
 * @param priority The new issue's priority; Medium when it is left out.
 * @param story The story the new issue is hung into, last in its list; none when it is left out.
 * @param state The requested initial state. Without a state the issue is made in the workflow's
 *     first state. Under a story that stands in the pre-analysis it is made in the first state
 *     after it, whatever open state is named; a closed or unknown state is refused. A tracker's
 *     store checks the placement before creating anything and writes it in the create's single
 *     save; closed states are refused. Other stores create in the first state and then move,
 *     answering PartlySaved if that move fails.
 * @param confirm Whether the warnings of the move to state are confirmed, as a batch of moves
 *     confirms them, and the lines of the title and mustBeTrue that name who asked for them;
 *     without it such a line refuses the issue (TextNeedsConfirm). A dated line is refused either
 *     way (TextDated).
 * @param labels The new issue's topic labels; none when left out. On GitHub they are written in the
 *     create's single save and the issue read back, as an edit's labels are.
 */
public record NewIssueRequest(
        @Nullable String requestKey,
        String repository,
        String title,
        String mustBeTrue,
        @Nullable Size size,
        @Nullable Long estimateMinutes,
        @Nullable Worker worker,
        Map<String, String> seen,
        @Nullable String proposedBy,
        @Nullable Priority priority,
        @Nullable String story,
        @Nullable String state,
        @Nullable Boolean confirm,
        @Nullable List<TopicLabel> labels)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<NewIssueRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String requestKey = members_.optional("requestKey", Shapes.TEXT);
                        final String repository = members_.required("repository", Shapes.TEXT);
                        final String title = members_.required("title", Shapes.TEXT);
                        final String mustBeTrue = members_.required("mustBeTrue", Shapes.TEXT);
                        final Size size = members_.optional("size", Shapes.word(Size::of));
                        final Long estimateMinutes =
                                members_.optional("estimateMinutes", Shapes.WHOLE);
                        final Worker worker = members_.optional("worker", Shapes.word(Worker::of));
                        final Map<String, String> seen =
                                members_.required("seen", Shapes.map(Shapes.TEXT));
                        final String proposedBy = members_.optional("proposedBy", Shapes.TEXT);
                        final Priority priority =
                                members_.optional("priority", Shapes.word(Priority::of));
                        final String story = members_.optional("story", Shapes.TEXT);
                        final String state = members_.optional("state", Shapes.TEXT);
                        final Boolean confirm = members_.optional("confirm", Shapes.TRUTH);
                        final List<TopicLabel> labels =
                                members_.optional(
                                        "labels", Shapes.list(Shapes.word(TopicLabel::of)));
                        if (!members_.sound()
                                || repository == null
                                || title == null
                                || mustBeTrue == null
                                || seen == null) {
                            return null;
                        }
                        return new NewIssueRequest(
                                requestKey,
                                repository,
                                title,
                                mustBeTrue,
                                size,
                                estimateMinutes,
                                worker,
                                seen,
                                proposedBy,
                                priority,
                                story,
                                state,
                                confirm,
                                labels);
                    });

    /** Refuses a missing member and copies the lists. */
    public NewIssueRequest {
        Objects.requireNonNull(repository, "repository");
        Objects.requireNonNull(title, "title");
        Objects.requireNonNull(mustBeTrue, "mustBeTrue");
        seen = Shapes.copy(seen);
        labels = labels == null ? null : List.copyOf(labels);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<NewIssueRequest> read(final @Nullable Object document) {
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
        document.put("repository", this.repository);
        document.put("title", this.title);
        document.put("mustBeTrue", this.mustBeTrue);
        if (this.size != null) {
            document.put("size", this.size.text());
        }
        if (this.estimateMinutes != null) {
            document.put("estimateMinutes", this.estimateMinutes);
        }
        if (this.worker != null) {
            document.put("worker", this.worker.text());
        }
        document.put("seen", this.seen);
        if (this.proposedBy != null) {
            document.put("proposedBy", this.proposedBy);
        }
        if (this.priority != null) {
            document.put("priority", this.priority.text());
        }
        if (this.story != null) {
            document.put("story", this.story);
        }
        if (this.state != null) {
            document.put("state", this.state);
        }
        if (this.confirm != null) {
            document.put("confirm", this.confirm);
        }
        if (this.labels != null) {
            document.put("labels", Shapes.each(this.labels, each1 -> each1.text()));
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
                .repository(this.repository)
                .title(this.title)
                .mustBeTrue(this.mustBeTrue)
                .size(this.size)
                .estimateMinutes(this.estimateMinutes)
                .worker(this.worker)
                .seen(this.seen)
                .proposedBy(this.proposedBy)
                .priority(this.priority)
                .story(this.story)
                .state(this.state)
                .confirm(this.confirm)
                .labels(this.labels);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "NewIssueRequest[requestKey, repository, title, mustBeTrue, size, estimateMinutes,"
                   + " worker, seen, proposedBy, priority, story, state, confirm, labels]";
    }

    /**
     * What could be read; a member is absent when it was missing or unreadable, and the faults say
     * which.
     *
     * @param requestKey As {@link NewIssueRequest#requestKey}.
     * @param repository As {@link NewIssueRequest#repository}.
     * @param title As {@link NewIssueRequest#title}.
     * @param mustBeTrue As {@link NewIssueRequest#mustBeTrue}.
     * @param size As {@link NewIssueRequest#size}.
     * @param estimateMinutes As {@link NewIssueRequest#estimateMinutes}.
     * @param worker As {@link NewIssueRequest#worker}.
     * @param seen As {@link NewIssueRequest#seen}.
     * @param proposedBy As {@link NewIssueRequest#proposedBy}.
     * @param priority As {@link NewIssueRequest#priority}.
     * @param story As {@link NewIssueRequest#story}.
     * @param state As {@link NewIssueRequest#state}.
     * @param confirm As {@link NewIssueRequest#confirm}.
     * @param labels As {@link NewIssueRequest#labels}.
     */
    public record Draft(
            @Nullable String requestKey,
            @Nullable String repository,
            @Nullable String title,
            @Nullable String mustBeTrue,
            @Nullable Size size,
            @Nullable Long estimateMinutes,
            @Nullable Worker worker,
            @Nullable Map<String, @Nullable String> seen,
            @Nullable String proposedBy,
            @Nullable Priority priority,
            @Nullable String story,
            @Nullable String state,
            @Nullable Boolean confirm,
            @Nullable List<@Nullable TopicLabel> labels) {

        /** How it is read. */
        public static final Shape<Draft> SHAPE =
                Shapes.object(
                        members_ ->
                                new Draft(
                                        members_.optional("requestKey", Shapes.TEXT),
                                        members_.required("repository", Shapes.TEXT),
                                        members_.required("title", Shapes.TEXT),
                                        members_.required("mustBeTrue", Shapes.TEXT),
                                        members_.optional("size", Shapes.word(Size::of)),
                                        members_.optional("estimateMinutes", Shapes.WHOLE),
                                        members_.optional("worker", Shapes.word(Worker::of)),
                                        members_.required("seen", Shapes.draftMap(Shapes.TEXT)),
                                        members_.optional("proposedBy", Shapes.TEXT),
                                        members_.optional("priority", Shapes.word(Priority::of)),
                                        members_.optional("story", Shapes.TEXT),
                                        members_.optional("state", Shapes.TEXT),
                                        members_.optional("confirm", Shapes.TRUTH),
                                        members_.optional(
                                                "labels",
                                                Shapes.draftList(Shapes.word(TopicLabel::of)))));

        /** The draft with nothing in it. */
        public static final Draft EMPTY =
                new Draft(
                        null, null, null, null, null, null, null, null, null, null, null, null,
                        null, null);

        /** Names the members, never a value. */
        @Override
        public String toString() {
            return "NewIssueRequest.Draft[requestKey, repository, title, mustBeTrue, size,"
                       + " estimateMinutes, worker, seen, proposedBy, priority, story, state,"
                       + " confirm, labels]";
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String requestKey;
        private @Nullable String repository;
        private @Nullable String title;
        private @Nullable String mustBeTrue;
        private @Nullable Size size;
        private @Nullable Long estimateMinutes;
        private @Nullable Worker worker;
        private @Nullable Map<String, String> seen;
        private @Nullable String proposedBy;
        private @Nullable Priority priority;
        private @Nullable String story;
        private @Nullable String state;
        private @Nullable Boolean confirm;
        private @Nullable List<TopicLabel> labels;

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
         * Sets repository.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder repository(final String value) {
            this.repository = value;
            return this;
        }

        /**
         * Sets title.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder title(final String value) {
            this.title = value;
            return this;
        }

        /**
         * Sets mustBeTrue.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder mustBeTrue(final String value) {
            this.mustBeTrue = value;
            return this;
        }

        /**
         * Sets size.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder size(final @Nullable Size value) {
            this.size = value;
            return this;
        }

        /**
         * Sets estimateMinutes.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder estimateMinutes(final @Nullable Long value) {
            this.estimateMinutes = value;
            return this;
        }

        /**
         * Sets worker.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder worker(final @Nullable Worker value) {
            this.worker = value;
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
         * Sets proposedBy.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder proposedBy(final @Nullable String value) {
            this.proposedBy = value;
            return this;
        }

        /**
         * Sets priority.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder priority(final @Nullable Priority value) {
            this.priority = value;
            return this;
        }

        /**
         * Sets story.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder story(final @Nullable String value) {
            this.story = value;
            return this;
        }

        /**
         * Sets state.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder state(final @Nullable String value) {
            this.state = value;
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
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public NewIssueRequest build() {
            return new NewIssueRequest(
                    this.requestKey,
                    Objects.requireNonNull(this.repository, "repository"),
                    Objects.requireNonNull(this.title, "title"),
                    Objects.requireNonNull(this.mustBeTrue, "mustBeTrue"),
                    this.size,
                    this.estimateMinutes,
                    this.worker,
                    Objects.requireNonNull(this.seen, "seen"),
                    this.proposedBy,
                    this.priority,
                    this.story,
                    this.state,
                    this.confirm,
                    this.labels);
        }
    }
}
