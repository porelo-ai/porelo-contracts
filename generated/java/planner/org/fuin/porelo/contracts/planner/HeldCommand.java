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
 * One command of a held save, told by its kind, its target and where it stands; what it would
 * change is in its save's `changes`.
 *
 * @param id The command's id, its group's id and its place in the group.
 * @param kind What the command writes: WRITE a move's states, workers, priorities and reasons;
 *     SET_FIELDS an issue's fields; SET_TEXT an item's title and text; SET_BLOCKERS an issue's
 *     blockers; SET_STORY_ISSUES a story's issues; CORRECT_LABELS a repository's labels; COMMENT a
 *     comment; CREATE_ISSUE, CREATE_IDEA and CREATE_STORY a new item; ADD_UNLISTED an issue made
 *     outside the project.
 * @param target The issue or story the command writes, or for CORRECT_LABELS and a new item the
 *     repository it writes to, by its name as Name takes it, without `..`.
 * @param state QUEUED waits for the commands before it; DONE is written; REFUSED was refused by the
 *     store before it wrote anything; HELD may stand in part, or waits behind a command that does.
 * @param reason Why the command is refused or held, as the store's refusal of that name; NotOffered
 *     for a failure that is none of them, NONE for a command queued or done.
 * @param ending How the command itself ended: SAVED for one DONE; UNKNOWN for one that may have
 *     been written and is being looked up; NOT_SENT for one never sent, as behind another; REFUSED
 *     or HELD otherwise.
 * @param failure The kind of a failure the planner did not foresee, by its class alone, absent for
 *     any other reason; its words stand in the planner's log with the save's id.
 * @param subject What the reason is about, cleaned as every refusal's words are: at most 256
 *     characters, no control, format, private-use, unassigned or separator character and no blank
 *     that shows as nothing; empty when the reason names nothing or its words were not clean.
 * @param creates What the command makes, present only for a CREATE_ISSUE, CREATE_IDEA or
 *     CREATE_STORY not yet written whose titles are all clean; the kind of item comes from `kind`
 *     and its repository from `target`.
 */
public record HeldCommand(
        String id,
        String kind,
        String target,
        String state,
        String reason,
        @Nullable String ending,
        @Nullable String failure,
        String subject,
        @Nullable HeldCreate creates)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<HeldCommand> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String id = members_.required("id", Shapes.TEXT);
                        final String kind = members_.required("kind", Shapes.TEXT);
                        final String target = members_.required("target", Shapes.TEXT);
                        final String state = members_.required("state", Shapes.TEXT);
                        final String reason = members_.required("reason", Shapes.TEXT);
                        final String ending = members_.optional("ending", Shapes.TEXT);
                        final String failure = members_.optional("failure", Shapes.TEXT);
                        final String subject = members_.required("subject", Shapes.TEXT);
                        final HeldCreate creates = members_.optional("creates", HeldCreate.SHAPE);
                        if (!members_.sound()
                                || id == null
                                || kind == null
                                || target == null
                                || state == null
                                || reason == null
                                || subject == null) {
                            return null;
                        }
                        return new HeldCommand(
                                id, kind, target, state, reason, ending, failure, subject, creates);
                    });

    /** Refuses a missing member and copies the lists. */
    public HeldCommand {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(kind, "kind");
        Objects.requireNonNull(target, "target");
        Objects.requireNonNull(state, "state");
        Objects.requireNonNull(reason, "reason");
        Objects.requireNonNull(subject, "subject");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<HeldCommand> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("id", this.id);
        document.put("kind", this.kind);
        document.put("target", this.target);
        document.put("state", this.state);
        document.put("reason", this.reason);
        if (this.ending != null) {
            document.put("ending", this.ending);
        }
        if (this.failure != null) {
            document.put("failure", this.failure);
        }
        document.put("subject", this.subject);
        if (this.creates != null) {
            document.put("creates", this.creates.toDocument());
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
                .id(this.id)
                .kind(this.kind)
                .target(this.target)
                .state(this.state)
                .reason(this.reason)
                .ending(this.ending)
                .failure(this.failure)
                .subject(this.subject)
                .creates(this.creates);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "HeldCommand[id, kind, target, state, reason, ending, failure, subject, creates]";
    }

    /** The words {@code kind} has today; a reader passes over one it does not know. */
    public static final class KindWords {
        /** WRITE. */
        public static final String WRITE = "WRITE";

        /** SET_FIELDS. */
        public static final String SET_FIELDS = "SET_FIELDS";

        /** SET_TEXT. */
        public static final String SET_TEXT = "SET_TEXT";

        /** SET_BLOCKERS. */
        public static final String SET_BLOCKERS = "SET_BLOCKERS";

        /** SET_STORY_ISSUES. */
        public static final String SET_STORY_ISSUES = "SET_STORY_ISSUES";

        /** CORRECT_LABELS. */
        public static final String CORRECT_LABELS = "CORRECT_LABELS";

        /** COMMENT. */
        public static final String COMMENT = "COMMENT";

        /** CREATE_ISSUE. */
        public static final String CREATE_ISSUE = "CREATE_ISSUE";

        /** CREATE_IDEA. */
        public static final String CREATE_IDEA = "CREATE_IDEA";

        /** CREATE_STORY. */
        public static final String CREATE_STORY = "CREATE_STORY";

        /** ADD_UNLISTED. */
        public static final String ADD_UNLISTED = "ADD_UNLISTED";

        private KindWords() {
            throw new UnsupportedOperationException("Utility class");
        }
    }

    /** The words {@code state} has today; a reader passes over one it does not know. */
    public static final class StateWords {
        /** QUEUED. */
        public static final String QUEUED = "QUEUED";

        /** DONE. */
        public static final String DONE = "DONE";

        /** REFUSED. */
        public static final String REFUSED = "REFUSED";

        /** HELD. */
        public static final String HELD = "HELD";

        private StateWords() {
            throw new UnsupportedOperationException("Utility class");
        }
    }

    /** The words {@code reason} has today; a reader passes over one it does not know. */
    public static final class ReasonWords {
        /** NONE. */
        public static final String NONE = "NONE";

        /** NoSuchStory. */
        public static final String NO_SUCH_STORY = "NoSuchStory";

        /** NoSuchIssue. */
        public static final String NO_SUCH_ISSUE = "NoSuchIssue";

        /** WorkflowMissing. */
        public static final String WORKFLOW_MISSING = "WorkflowMissing";

        /** CredentialRefused. */
        public static final String CREDENTIAL_REFUSED = "CredentialRefused";

        /** NoForgeAccess. */
        public static final String NO_FORGE_ACCESS = "NoForgeAccess";

        /** VaultLocked. */
        public static final String VAULT_LOCKED = "VaultLocked";

        /** Unreachable. */
        public static final String UNREACHABLE = "Unreachable";

        /** Unreadable. */
        public static final String UNREADABLE = "Unreadable";

        /** ItemsDirectoryRefused. */
        public static final String ITEMS_DIRECTORY_REFUSED = "ItemsDirectoryRefused";

        /** StaleRevision. */
        public static final String STALE_REVISION = "StaleRevision";

        /** Changed. */
        public static final String CHANGED = "Changed";

        /** BasisIncomplete. */
        public static final String BASIS_INCOMPLETE = "BasisIncomplete";

        /** NotSavable. */
        public static final String NOT_SAVABLE = "NotSavable";

        /** InStory. */
        public static final String IN_STORY = "InStory";

        /** Busy. */
        public static final String BUSY = "Busy";

        /** PartlySaved. */
        public static final String PARTLY_SAVED = "PartlySaved";

        /** LabelsNotKept. */
        public static final String LABELS_NOT_KEPT = "LabelsNotKept";

        /** NotOffered. */
        public static final String NOT_OFFERED = "NotOffered";

        private ReasonWords() {
            throw new UnsupportedOperationException("Utility class");
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String id;
        private @Nullable String kind;
        private @Nullable String target;
        private @Nullable String state;
        private @Nullable String reason;
        private @Nullable String ending;
        private @Nullable String failure;
        private @Nullable String subject;
        private @Nullable HeldCreate creates;

        private Builder() {}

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
         * Sets target.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder target(final String value) {
            this.target = value;
            return this;
        }

        /**
         * Sets state.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder state(final String value) {
            this.state = value;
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
         * Sets ending.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder ending(final @Nullable String value) {
            this.ending = value;
            return this;
        }

        /**
         * Sets failure.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder failure(final @Nullable String value) {
            this.failure = value;
            return this;
        }

        /**
         * Sets subject.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder subject(final String value) {
            this.subject = value;
            return this;
        }

        /**
         * Sets creates.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder creates(final @Nullable HeldCreate value) {
            this.creates = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public HeldCommand build() {
            return new HeldCommand(
                    Objects.requireNonNull(this.id, "id"),
                    Objects.requireNonNull(this.kind, "kind"),
                    Objects.requireNonNull(this.target, "target"),
                    Objects.requireNonNull(this.state, "state"),
                    Objects.requireNonNull(this.reason, "reason"),
                    this.ending,
                    this.failure,
                    Objects.requireNonNull(this.subject, "subject"),
                    this.creates);
        }
    }
}
