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
 * A new story over issues that stand on the board, with the versions seen; its targets are the
 * issues named, and on a retry the story the earlier attempt made. No other member is taken, and no
 * new issue is made.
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
 * @param story A new story's title, what a user gains, its test and its priority, saved in the
 *     project's own repository; its state is the one the request that carries it gives it: the
 *     workflow's first state for an idea, its issues' for a story over issues that stand.
 * @param existing The issues the story takes, in its order, each named once.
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
public record StoryFromIssuesRequest(
        @Nullable String requestKey,
        IdeaStory story,
        List<String> existing,
        Map<String, String> seen,
        @Nullable Boolean confirm)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<StoryFromIssuesRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String requestKey = members_.optional("requestKey", Shapes.TEXT);
                        final IdeaStory story = members_.required("story", IdeaStory.SHAPE);
                        final List<String> existing =
                                members_.required("existing", Shapes.list(Shapes.TEXT));
                        final Map<String, String> seen =
                                members_.required("seen", Shapes.map(Shapes.TEXT));
                        final Boolean confirm = members_.optional("confirm", Shapes.TRUTH);
                        if (!members_.sound()
                                || story == null
                                || existing == null
                                || seen == null) {
                            return null;
                        }
                        return new StoryFromIssuesRequest(
                                requestKey, story, existing, seen, confirm);
                    });

    /** Refuses a missing member and copies the lists. */
    public StoryFromIssuesRequest {
        Objects.requireNonNull(story, "story");
        existing = List.copyOf(existing);
        seen = Shapes.copy(seen);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<StoryFromIssuesRequest> read(final @Nullable Object document) {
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
        document.put("story", this.story.toDocument());
        document.put("existing", this.existing);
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
                .story(this.story)
                .existing(this.existing)
                .seen(this.seen)
                .confirm(this.confirm);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "StoryFromIssuesRequest[requestKey, story, existing, seen, confirm]";
    }

    /**
     * What could be read; a member is absent when it was missing or unreadable, and the faults say
     * which.
     *
     * @param requestKey As {@link StoryFromIssuesRequest#requestKey}.
     * @param story As {@link StoryFromIssuesRequest#story}.
     * @param existing As {@link StoryFromIssuesRequest#existing}.
     * @param seen As {@link StoryFromIssuesRequest#seen}.
     * @param confirm As {@link StoryFromIssuesRequest#confirm}.
     */
    public record Draft(
            @Nullable String requestKey,
            IdeaStory.@Nullable Draft story,
            @Nullable List<@Nullable String> existing,
            @Nullable Map<String, @Nullable String> seen,
            @Nullable Boolean confirm) {

        /** How it is read. */
        public static final Shape<Draft> SHAPE =
                Shapes.object(
                        members_ ->
                                new Draft(
                                        members_.optional("requestKey", Shapes.TEXT),
                                        members_.required("story", IdeaStory.Draft.SHAPE),
                                        members_.required(
                                                "existing", Shapes.draftList(Shapes.TEXT)),
                                        members_.required("seen", Shapes.draftMap(Shapes.TEXT)),
                                        members_.optional("confirm", Shapes.TRUTH)));

        /** The draft with nothing in it. */
        public static final Draft EMPTY = new Draft(null, null, null, null, null);

        /** Names the members, never a value. */
        @Override
        public String toString() {
            return "StoryFromIssuesRequest.Draft[requestKey, story, existing, seen, confirm]";
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String requestKey;
        private @Nullable IdeaStory story;
        private @Nullable List<String> existing;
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
         * Sets story.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder story(final IdeaStory value) {
            this.story = value;
            return this;
        }

        /**
         * Sets existing.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder existing(final List<String> value) {
            this.existing = value;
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
        public StoryFromIssuesRequest build() {
            return new StoryFromIssuesRequest(
                    this.requestKey,
                    Objects.requireNonNull(this.story, "story"),
                    Objects.requireNonNull(this.existing, "existing"),
                    Objects.requireNonNull(this.seen, "seen"),
                    this.confirm);
        }
    }
}
