package org.fuin.porelo.contracts.planner;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.fuin.porelo.contracts.base.DraftReading;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * Fields of many issues and priorities of stories, set in one save.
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
 * @param issues The member issues.
 * @param stories The member stories.
 */
public record ManyFields(
        @Nullable String requestKey,
        @Nullable List<IssueFieldsSet> issues,
        @Nullable List<StoryPrioritySet> stories)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<ManyFields> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String requestKey = members_.optional("requestKey", Shapes.TEXT);
                        final List<IssueFieldsSet> issues =
                                members_.optional("issues", Shapes.list(IssueFieldsSet.SHAPE));
                        final List<StoryPrioritySet> stories =
                                members_.optional("stories", Shapes.list(StoryPrioritySet.SHAPE));
                        if (!members_.sound()) {
                            return null;
                        }
                        return new ManyFields(requestKey, issues, stories);
                    });

    /** Refuses a missing member and copies the lists. */
    public ManyFields {
        issues = issues == null ? null : List.copyOf(issues);
        stories = stories == null ? null : List.copyOf(stories);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ManyFields> read(final @Nullable Object document) {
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
        if (this.issues != null) {
            document.put("issues", Shapes.each(this.issues, each1 -> each1.toDocument()));
        }
        if (this.stories != null) {
            document.put("stories", Shapes.each(this.stories, each1 -> each1.toDocument()));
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
        return new Builder().requestKey(this.requestKey).issues(this.issues).stories(this.stories);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ManyFields[requestKey, issues, stories]";
    }

    /**
     * What could be read; a member is absent when it was missing or unreadable, and the faults say
     * which.
     *
     * @param requestKey As {@link ManyFields#requestKey}.
     * @param issues As {@link ManyFields#issues}.
     * @param stories As {@link ManyFields#stories}.
     */
    public record Draft(
            @Nullable String requestKey,
            @Nullable List<IssueFieldsSet.@Nullable Draft> issues,
            @Nullable List<StoryPrioritySet.@Nullable Draft> stories) {

        /** How it is read. */
        public static final Shape<Draft> SHAPE =
                Shapes.object(
                        members_ ->
                                new Draft(
                                        members_.optional("requestKey", Shapes.TEXT),
                                        members_.optional(
                                                "issues",
                                                Shapes.draftList(IssueFieldsSet.Draft.SHAPE)),
                                        members_.optional(
                                                "stories",
                                                Shapes.draftList(StoryPrioritySet.Draft.SHAPE))));

        /** The draft with nothing in it. */
        public static final Draft EMPTY = new Draft(null, null, null);

        /** Names the members, never a value. */
        @Override
        public String toString() {
            return "ManyFields.Draft[requestKey, issues, stories]";
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String requestKey;
        private @Nullable List<IssueFieldsSet> issues;
        private @Nullable List<StoryPrioritySet> stories;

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
         * Sets issues.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder issues(final @Nullable List<IssueFieldsSet> value) {
            this.issues = value;
            return this;
        }

        /**
         * Sets stories.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder stories(final @Nullable List<StoryPrioritySet> value) {
            this.stories = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ManyFields build() {
            return new ManyFields(this.requestKey, this.issues, this.stories);
        }
    }
}
