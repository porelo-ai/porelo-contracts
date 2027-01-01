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
 * The record AssistantRequest.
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
 * @param words The person's first words to the assistant, an idea or a task, not blank, counted in
 *     Unicode code points.
 * @param confirm Whether the caller confirms the lines of the words that name who asked for them;
 *     without it such a line refuses the offer (TextNeedsConfirm). A dated line is refused either
 *     way (TextDated); a refused offer is not recorded.
 * @param agent The agent the person chose for the assistant, 1 to 128 UTF-16 code units, not blank,
 *     with no control character. It must be an agent a sound work rule offers, else the request is
 *     refused (WorkRefused) before anything is recorded. `agent` and `model` come together: one
 *     without the other is refused (InvalidSettings). With both absent the planner takes the first
 *     sound work rule's agent, model and effort.
 * @param model The model the person chose, with the same bounds as `agent`; any plain name, the
 *     rule's own only being the default.
 * @param story The story the assistant is for: an open story without issues, or only with issues
 *     closed as not planned, in a state before the pre-analysis. Absent for an assistant of no
 *     story.
 * @param seen The versions seen; the target is the story. `story` and `seen` come together: one
 *     without the other is refused (InvalidSettings).
 */
public record AssistantRequest(
        @Nullable String requestKey,
        String words,
        @Nullable Boolean confirm,
        @Nullable String agent,
        @Nullable String model,
        @Nullable String story,
        @Nullable Map<String, String> seen)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<AssistantRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String requestKey = members_.optional("requestKey", Shapes.TEXT);
                        final String words = members_.required("words", Shapes.TEXT);
                        final Boolean confirm = members_.optional("confirm", Shapes.TRUTH);
                        final String agent = members_.optional("agent", Shapes.TEXT);
                        final String model = members_.optional("model", Shapes.TEXT);
                        final String story = members_.optional("story", Shapes.TEXT);
                        final Map<String, String> seen =
                                members_.optional("seen", Shapes.map(Shapes.TEXT));
                        if (!members_.sound() || words == null) {
                            return null;
                        }
                        return new AssistantRequest(
                                requestKey, words, confirm, agent, model, story, seen);
                    });

    /** Refuses a missing member and copies the lists. */
    public AssistantRequest {
        Objects.requireNonNull(words, "words");
        seen = seen == null ? null : Shapes.copy(seen);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<AssistantRequest> read(final @Nullable Object document) {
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
        document.put("words", this.words);
        if (this.confirm != null) {
            document.put("confirm", this.confirm);
        }
        if (this.agent != null) {
            document.put("agent", this.agent);
        }
        if (this.model != null) {
            document.put("model", this.model);
        }
        if (this.story != null) {
            document.put("story", this.story);
        }
        if (this.seen != null) {
            document.put("seen", this.seen);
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
                .words(this.words)
                .confirm(this.confirm)
                .agent(this.agent)
                .model(this.model)
                .story(this.story)
                .seen(this.seen);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "AssistantRequest[requestKey, words, confirm, agent, model, story, seen]";
    }

    /**
     * What could be read; a member is absent when it was missing or unreadable, and the faults say
     * which.
     *
     * @param requestKey As {@link AssistantRequest#requestKey}.
     * @param words As {@link AssistantRequest#words}.
     * @param confirm As {@link AssistantRequest#confirm}.
     * @param agent As {@link AssistantRequest#agent}.
     * @param model As {@link AssistantRequest#model}.
     * @param story As {@link AssistantRequest#story}.
     * @param seen As {@link AssistantRequest#seen}.
     */
    public record Draft(
            @Nullable String requestKey,
            @Nullable String words,
            @Nullable Boolean confirm,
            @Nullable String agent,
            @Nullable String model,
            @Nullable String story,
            @Nullable Map<String, @Nullable String> seen) {

        /** How it is read. */
        public static final Shape<Draft> SHAPE =
                Shapes.object(
                        members_ ->
                                new Draft(
                                        members_.optional("requestKey", Shapes.TEXT),
                                        members_.required("words", Shapes.TEXT),
                                        members_.optional("confirm", Shapes.TRUTH),
                                        members_.optional("agent", Shapes.TEXT),
                                        members_.optional("model", Shapes.TEXT),
                                        members_.optional("story", Shapes.TEXT),
                                        members_.optional("seen", Shapes.draftMap(Shapes.TEXT))));

        /** The draft with nothing in it. */
        public static final Draft EMPTY = new Draft(null, null, null, null, null, null, null);

        /** Names the members, never a value. */
        @Override
        public String toString() {
            return "AssistantRequest.Draft[requestKey, words, confirm, agent, model, story, seen]";
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String requestKey;
        private @Nullable String words;
        private @Nullable Boolean confirm;
        private @Nullable String agent;
        private @Nullable String model;
        private @Nullable String story;
        private @Nullable Map<String, String> seen;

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
         * Sets words.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder words(final String value) {
            this.words = value;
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
         * Sets agent.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder agent(final @Nullable String value) {
            this.agent = value;
            return this;
        }

        /**
         * Sets model.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder model(final @Nullable String value) {
            this.model = value;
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
         * Sets seen.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder seen(final @Nullable Map<String, String> value) {
            this.seen = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public AssistantRequest build() {
            return new AssistantRequest(
                    this.requestKey,
                    Objects.requireNonNull(this.words, "words"),
                    this.confirm,
                    this.agent,
                    this.model,
                    this.story,
                    this.seen);
        }
    }
}
