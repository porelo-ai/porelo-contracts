package org.fuin.porelo.contracts.adapter.issues;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * One change. Which kinds a member belongs to is said at the member; for every other kind it is
 * left out.
 *
 * @param id The member id.
 * @param kind What a command does. One of `createIssue`, `setTitle`, `setBody`, `setType`, `close`,
 *     `reopen`, `setAssignees`, `setLabels`, `setParent`, `setChildren`, `setBlockers`,
 *     `putOnBoard`, `moveTo`, `rank`, `setField`, `addComment`, `createLabel`, `updateLabel`,
 *     `deleteLabel`.
 * @param issue every case on an issue; createIssue's local id as issue.local
 * @param scope createIssue, createLabel, updateLabel, deleteLabel
 * @param text createIssue's title, setTitle, setBody, addComment
 * @param body createIssue's body
 * @param type createIssue, setType
 * @param reason close
 * @param members setAssignees, setLabels
 * @param issues setChildren, setBlockers
 * @param parent setParent; absent clears it
 * @param column moveTo
 * @param position rank
 * @param field setField
 * @param value setField; absent value clears it
 * @param label label cases
 * @param name label cases
 * @param edit label cases
 */
public record Command(
        String id,
        CommandKind kind,
        @Nullable IssueId issue,
        @Nullable String scope,
        @Nullable String text,
        @Nullable String body,
        @Nullable String type,
        @Nullable CloseReason reason,
        @Nullable Members members,
        @Nullable MembersOfIssues issues,
        @Nullable IssueId parent,
        @Nullable String column,
        @Nullable Position position,
        @Nullable String field,
        @Nullable FieldValue value,
        @Nullable Label label,
        @Nullable String name,
        @Nullable LabelEdit edit)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<Command> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String id = members_.required("id", Shapes.TEXT);
                        final CommandKind kind =
                                members_.required("kind", Shapes.word(CommandKind::of));
                        final IssueId issue = members_.optional("issue", IssueId.SHAPE);
                        final String scope = members_.optional("scope", Shapes.TEXT);
                        final String text = members_.optional("text", Shapes.TEXT);
                        final String body = members_.optional("body", Shapes.TEXT);
                        final String type = members_.optional("type", Shapes.TEXT);
                        final CloseReason reason =
                                members_.optional("reason", Shapes.word(CloseReason::of));
                        final Members members = members_.optional("members", Members.SHAPE);
                        final MembersOfIssues issues =
                                members_.optional("issues", MembersOfIssues.SHAPE);
                        final IssueId parent = members_.optional("parent", IssueId.SHAPE);
                        final String column = members_.optional("column", Shapes.TEXT);
                        final Position position = members_.optional("position", Position.SHAPE);
                        final String field = members_.optional("field", Shapes.TEXT);
                        final FieldValue value = members_.optional("value", FieldValue.SHAPE);
                        final Label label = members_.optional("label", Label.SHAPE);
                        final String name = members_.optional("name", Shapes.TEXT);
                        final LabelEdit edit = members_.optional("edit", LabelEdit.SHAPE);
                        if (!members_.sound() || id == null || kind == null) {
                            return null;
                        }
                        return new Command(
                                id, kind, issue, scope, text, body, type, reason, members, issues,
                                parent, column, position, field, value, label, name, edit);
                    });

    /** Refuses a missing member and copies the lists. */
    public Command {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(kind, "kind");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<Command> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("id", this.id);
        document.put("kind", this.kind.text());
        if (this.issue != null) {
            document.put("issue", this.issue.toDocument());
        }
        if (this.scope != null) {
            document.put("scope", this.scope);
        }
        if (this.text != null) {
            document.put("text", this.text);
        }
        if (this.body != null) {
            document.put("body", this.body);
        }
        if (this.type != null) {
            document.put("type", this.type);
        }
        if (this.reason != null) {
            document.put("reason", this.reason.text());
        }
        if (this.members != null) {
            document.put("members", this.members.toDocument());
        }
        if (this.issues != null) {
            document.put("issues", this.issues.toDocument());
        }
        if (this.parent != null) {
            document.put("parent", this.parent.toDocument());
        }
        if (this.column != null) {
            document.put("column", this.column);
        }
        if (this.position != null) {
            document.put("position", this.position.toDocument());
        }
        if (this.field != null) {
            document.put("field", this.field);
        }
        if (this.value != null) {
            document.put("value", this.value.toDocument());
        }
        if (this.label != null) {
            document.put("label", this.label.toDocument());
        }
        if (this.name != null) {
            document.put("name", this.name);
        }
        if (this.edit != null) {
            document.put("edit", this.edit.toDocument());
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
                .issue(this.issue)
                .scope(this.scope)
                .text(this.text)
                .body(this.body)
                .type(this.type)
                .reason(this.reason)
                .members(this.members)
                .issues(this.issues)
                .parent(this.parent)
                .column(this.column)
                .position(this.position)
                .field(this.field)
                .value(this.value)
                .label(this.label)
                .name(this.name)
                .edit(this.edit);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "Command[id, kind, issue, scope, text, body, type, reason, members, issues, parent,"
                   + " column, position, field, value, label, name, edit]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String id;
        private @Nullable CommandKind kind;
        private @Nullable IssueId issue;
        private @Nullable String scope;
        private @Nullable String text;
        private @Nullable String body;
        private @Nullable String type;
        private @Nullable CloseReason reason;
        private @Nullable Members members;
        private @Nullable MembersOfIssues issues;
        private @Nullable IssueId parent;
        private @Nullable String column;
        private @Nullable Position position;
        private @Nullable String field;
        private @Nullable FieldValue value;
        private @Nullable Label label;
        private @Nullable String name;
        private @Nullable LabelEdit edit;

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
        public Builder kind(final CommandKind value) {
            this.kind = value;
            return this;
        }

        /**
         * Sets issue.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder issue(final @Nullable IssueId value) {
            this.issue = value;
            return this;
        }

        /**
         * Sets scope.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder scope(final @Nullable String value) {
            this.scope = value;
            return this;
        }

        /**
         * Sets text.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder text(final @Nullable String value) {
            this.text = value;
            return this;
        }

        /**
         * Sets body.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder body(final @Nullable String value) {
            this.body = value;
            return this;
        }

        /**
         * Sets type.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder type(final @Nullable String value) {
            this.type = value;
            return this;
        }

        /**
         * Sets reason.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder reason(final @Nullable CloseReason value) {
            this.reason = value;
            return this;
        }

        /**
         * Sets members.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder members(final @Nullable Members value) {
            this.members = value;
            return this;
        }

        /**
         * Sets issues.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder issues(final @Nullable MembersOfIssues value) {
            this.issues = value;
            return this;
        }

        /**
         * Sets parent.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder parent(final @Nullable IssueId value) {
            this.parent = value;
            return this;
        }

        /**
         * Sets column.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder column(final @Nullable String value) {
            this.column = value;
            return this;
        }

        /**
         * Sets position.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder position(final @Nullable Position value) {
            this.position = value;
            return this;
        }

        /**
         * Sets field.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder field(final @Nullable String value) {
            this.field = value;
            return this;
        }

        /**
         * Sets value.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder value(final @Nullable FieldValue value) {
            this.value = value;
            return this;
        }

        /**
         * Sets label.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder label(final @Nullable Label value) {
            this.label = value;
            return this;
        }

        /**
         * Sets name.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder name(final @Nullable String value) {
            this.name = value;
            return this;
        }

        /**
         * Sets edit.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder edit(final @Nullable LabelEdit value) {
            this.edit = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public Command build() {
            return new Command(
                    Objects.requireNonNull(this.id, "id"),
                    Objects.requireNonNull(this.kind, "kind"),
                    this.issue,
                    this.scope,
                    this.text,
                    this.body,
                    this.type,
                    this.reason,
                    this.members,
                    this.issues,
                    this.parent,
                    this.column,
                    this.position,
                    this.field,
                    this.value,
                    this.label,
                    this.name,
                    this.edit);
        }
    }
}
