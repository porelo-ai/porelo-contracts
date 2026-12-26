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
 * A correction the person confirmed, with the digest of its preview and the versions seen, its
 * preview's targets; it names exactly one story, one issue or one repository. A repository's has no
 * targets and sends `seen` as exactly `{}`.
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
 * @param story A story's identifier, as the project's tracker or its local store names it, such as
 *     `web#502` or `NOMBA-123456`: a letter or digit first, then letters, digits, `.`, `_`, `#` and
 *     `-`, without `..`, at most 128 characters. Only the store knows its form, so a reader
 *     compares it as a whole and takes nothing out of it; the order is its `sortKey`, the short
 *     form to show its `shortName`.
 * @param issue An issue's identifier, as the project's tracker or its local store names it, such as
 *     `web#502` or `NOMBA-123456`: a letter or digit first, then letters, digits, `.`, `_`, `#` and
 *     `-`, without `..`, at most 128 characters. Only the store knows its form, so a reader
 *     compares it as a whole and takes nothing out of it; the order is its `sortKey`, the short
 *     form to show its `shortName`.
 * @param repository The name of a project or a repository.
 * @param warning The member warning.
 * @param choice What the person picked, as its preview was asked with; left out for a Labels.
 * @param digest A SHA-256 over what a preview showed, as 64 lower-case hexadecimal characters;
 *     opaque to the window, which only sends it back with the save.
 */
public record CorrectionConfirm(
        @Nullable String requestKey,
        Map<String, String> seen,
        @Nullable String story,
        @Nullable String issue,
        @Nullable String repository,
        String warning,
        @Nullable String choice,
        String digest)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<CorrectionConfirm> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String requestKey = members_.optional("requestKey", Shapes.TEXT);
                        final Map<String, String> seen =
                                members_.required("seen", Shapes.map(Shapes.TEXT));
                        final String story = members_.optional("story", Shapes.TEXT);
                        final String issue = members_.optional("issue", Shapes.TEXT);
                        final String repository = members_.optional("repository", Shapes.TEXT);
                        final String warning = members_.required("warning", Shapes.TEXT);
                        final String choice = members_.optional("choice", Shapes.TEXT);
                        final String digest = members_.required("digest", Shapes.TEXT);
                        if (!members_.sound()
                                || seen == null
                                || warning == null
                                || digest == null) {
                            return null;
                        }
                        return new CorrectionConfirm(
                                requestKey,
                                seen,
                                story,
                                issue,
                                repository,
                                warning,
                                choice,
                                digest);
                    });

    /** Refuses a missing member and copies the lists. */
    public CorrectionConfirm {
        seen = Shapes.copy(seen);
        Objects.requireNonNull(warning, "warning");
        Objects.requireNonNull(digest, "digest");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<CorrectionConfirm> read(final @Nullable Object document) {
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
        document.put("seen", this.seen);
        if (this.story != null) {
            document.put("story", this.story);
        }
        if (this.issue != null) {
            document.put("issue", this.issue);
        }
        if (this.repository != null) {
            document.put("repository", this.repository);
        }
        document.put("warning", this.warning);
        if (this.choice != null) {
            document.put("choice", this.choice);
        }
        document.put("digest", this.digest);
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
                .seen(this.seen)
                .story(this.story)
                .issue(this.issue)
                .repository(this.repository)
                .warning(this.warning)
                .choice(this.choice)
                .digest(this.digest);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "CorrectionConfirm[requestKey, seen, story, issue, repository, warning, choice,"
                   + " digest]";
    }

    /**
     * What could be read; a member is absent when it was missing or unreadable, and the faults say
     * which.
     *
     * @param requestKey As {@link CorrectionConfirm#requestKey}.
     * @param seen As {@link CorrectionConfirm#seen}.
     * @param story As {@link CorrectionConfirm#story}.
     * @param issue As {@link CorrectionConfirm#issue}.
     * @param repository As {@link CorrectionConfirm#repository}.
     * @param warning As {@link CorrectionConfirm#warning}.
     * @param choice As {@link CorrectionConfirm#choice}.
     * @param digest As {@link CorrectionConfirm#digest}.
     */
    public record Draft(
            @Nullable String requestKey,
            @Nullable Map<String, @Nullable String> seen,
            @Nullable String story,
            @Nullable String issue,
            @Nullable String repository,
            @Nullable String warning,
            @Nullable String choice,
            @Nullable String digest) {

        /** How it is read. */
        public static final Shape<Draft> SHAPE =
                Shapes.object(
                        members_ ->
                                new Draft(
                                        members_.optional("requestKey", Shapes.TEXT),
                                        members_.required("seen", Shapes.draftMap(Shapes.TEXT)),
                                        members_.optional("story", Shapes.TEXT),
                                        members_.optional("issue", Shapes.TEXT),
                                        members_.optional("repository", Shapes.TEXT),
                                        members_.required("warning", Shapes.TEXT),
                                        members_.optional("choice", Shapes.TEXT),
                                        members_.required("digest", Shapes.TEXT)));

        /** The draft with nothing in it. */
        public static final Draft EMPTY = new Draft(null, null, null, null, null, null, null, null);

        /** Names the members, never a value. */
        @Override
        public String toString() {
            return "CorrectionConfirm.Draft[requestKey, seen, story, issue, repository, warning,"
                       + " choice, digest]";
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String requestKey;
        private @Nullable Map<String, String> seen;
        private @Nullable String story;
        private @Nullable String issue;
        private @Nullable String repository;
        private @Nullable String warning;
        private @Nullable String choice;
        private @Nullable String digest;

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
         * Sets issue.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder issue(final @Nullable String value) {
            this.issue = value;
            return this;
        }

        /**
         * Sets repository.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder repository(final @Nullable String value) {
            this.repository = value;
            return this;
        }

        /**
         * Sets warning.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder warning(final String value) {
            this.warning = value;
            return this;
        }

        /**
         * Sets choice.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder choice(final @Nullable String value) {
            this.choice = value;
            return this;
        }

        /**
         * Sets digest.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder digest(final String value) {
            this.digest = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public CorrectionConfirm build() {
            return new CorrectionConfirm(
                    this.requestKey,
                    Objects.requireNonNull(this.seen, "seen"),
                    this.story,
                    this.issue,
                    this.repository,
                    Objects.requireNonNull(this.warning, "warning"),
                    this.choice,
                    Objects.requireNonNull(this.digest, "digest"));
        }
    }
}
