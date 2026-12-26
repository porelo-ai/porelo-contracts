package org.fuin.porelo.contracts.adapter.issues;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * One issue as the tracker shows it. fields holds each board field's value by the field's name.
 *
 * @param ref The id people see, and the issue's only name in every call and answer; no two issues
 *     share one. 1 to 200 characters, without white space, a control character, a colon, a comma or
 *     an at sign. For an issue of the board's scopes at most 128 ASCII letters, digits, ".", "_",
 *     "#" and "-", a letter or digit first and no "..". It holds a "/", such as other/repo#12, only
 *     for an issue outside those scopes, or where the id without one would break this form or name
 *     two issues. A caller that does not take such an issue leaves it out and reads the rest.
 * @param sortKey Puts issues in the order people of this tracker expect: two keys are compared
 *     character by character. 1 to 200 characters of printable ASCII. For sorting alone: it need
 *     not be unique, and nothing is looked up, stored as a reference or linked by it.
 * @param shortName The shortest form in which people of this tracker name the issue inside the
 *     project, such as #502, never cut to a width; the ref where there is no shorter one. One line
 *     of 1 to 200 characters, none of them a control character. For showing alone: it need not be
 *     unique, and nothing is looked up, stored as a reference or linked by it.
 * @param mention How a commit message names the issue so that the tracker finds it, such as
 *     shop/web#502. 1 to 200 characters of printable ASCII without a space, no "-" first and no
 *     "..".
 * @param url The member url.
 * @param scope The member scope.
 * @param version The member version.
 * @param updated The member updated.
 * @param created The member created.
 * @param author Who wrote it.
 * @param title The member title.
 * @param body The member body.
 * @param type The member type.
 * @param open The member open.
 * @param closed The member closed.
 * @param closeReason Why an issue is closed. One of `completed`, `notPlanned`.
 * @param assignees The member assignees.
 * @param labels The member labels.
 * @param parent The member parent.
 * @param children The member children.
 * @param blockedBy The member blockedBy.
 * @param onBoard The member onBoard.
 * @param archived The member archived.
 * @param column The member column.
 * @param movesTo The member movesTo.
 * @param fields The member fields.
 * @param fieldsSet The member fieldsSet.
 */
public record Issue(
        String ref,
        String sortKey,
        String shortName,
        String mention,
        String url,
        String scope,
        String version,
        String updated,
        @Nullable String created,
        @Nullable Author author,
        String title,
        String body,
        @Nullable String type,
        boolean open,
        @Nullable String closed,
        @Nullable CloseReason closeReason,
        List<String> assignees,
        List<String> labels,
        @Nullable String parent,
        List<String> children,
        List<String> blockedBy,
        boolean onBoard,
        boolean archived,
        @Nullable String column,
        List<String> movesTo,
        Map<String, FieldValue> fields,
        Map<String, String> fieldsSet)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<Issue> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String ref = members_.required("ref", Shapes.TEXT);
                        final String sortKey = members_.required("sortKey", Shapes.TEXT);
                        final String shortName = members_.required("shortName", Shapes.TEXT);
                        final String mention = members_.required("mention", Shapes.TEXT);
                        final String url = members_.required("url", Shapes.TEXT);
                        final String scope = members_.required("scope", Shapes.TEXT);
                        final String version = members_.required("version", Shapes.TEXT);
                        final String updated = members_.required("updated", Shapes.TEXT);
                        final String created = members_.optional("created", Shapes.TEXT);
                        final Author author = members_.optional("author", Author.SHAPE);
                        final String title = members_.required("title", Shapes.TEXT);
                        final String body = members_.required("body", Shapes.TEXT);
                        final String type = members_.optional("type", Shapes.TEXT);
                        final Boolean open = members_.required("open", Shapes.TRUTH);
                        final String closed = members_.optional("closed", Shapes.TEXT);
                        final CloseReason closeReason =
                                members_.optional("closeReason", Shapes.word(CloseReason::of));
                        final List<String> assignees =
                                members_.required("assignees", Shapes.list(Shapes.TEXT));
                        final List<String> labels =
                                members_.required("labels", Shapes.list(Shapes.TEXT));
                        final String parent = members_.optional("parent", Shapes.TEXT);
                        final List<String> children =
                                members_.required("children", Shapes.list(Shapes.TEXT));
                        final List<String> blockedBy =
                                members_.required("blockedBy", Shapes.list(Shapes.TEXT));
                        final Boolean onBoard = members_.required("onBoard", Shapes.TRUTH);
                        final Boolean archived = members_.required("archived", Shapes.TRUTH);
                        final String column = members_.optional("column", Shapes.TEXT);
                        final List<String> movesTo =
                                members_.required("movesTo", Shapes.list(Shapes.TEXT));
                        final Map<String, FieldValue> fields =
                                members_.required("fields", Shapes.map(FieldValue.SHAPE));
                        final Map<String, String> fieldsSet =
                                members_.required("fieldsSet", Shapes.map(Shapes.TEXT));
                        if (!members_.sound()
                                || ref == null
                                || sortKey == null
                                || shortName == null
                                || mention == null
                                || url == null
                                || scope == null
                                || version == null
                                || updated == null
                                || title == null
                                || body == null
                                || open == null
                                || assignees == null
                                || labels == null
                                || children == null
                                || blockedBy == null
                                || onBoard == null
                                || archived == null
                                || movesTo == null
                                || fields == null
                                || fieldsSet == null) {
                            return null;
                        }
                        return new Issue(
                                ref,
                                sortKey,
                                shortName,
                                mention,
                                url,
                                scope,
                                version,
                                updated,
                                created,
                                author,
                                title,
                                body,
                                type,
                                open,
                                closed,
                                closeReason,
                                assignees,
                                labels,
                                parent,
                                children,
                                blockedBy,
                                onBoard,
                                archived,
                                column,
                                movesTo,
                                fields,
                                fieldsSet);
                    });

    /** Refuses a missing member and copies the lists. */
    public Issue {
        Objects.requireNonNull(ref, "ref");
        Objects.requireNonNull(sortKey, "sortKey");
        Objects.requireNonNull(shortName, "shortName");
        Objects.requireNonNull(mention, "mention");
        Objects.requireNonNull(url, "url");
        Objects.requireNonNull(scope, "scope");
        Objects.requireNonNull(version, "version");
        Objects.requireNonNull(updated, "updated");
        Objects.requireNonNull(title, "title");
        Objects.requireNonNull(body, "body");
        assignees = List.copyOf(assignees);
        labels = List.copyOf(labels);
        children = List.copyOf(children);
        blockedBy = List.copyOf(blockedBy);
        movesTo = List.copyOf(movesTo);
        fields = Shapes.copy(fields);
        fieldsSet = Shapes.copy(fieldsSet);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<Issue> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("ref", this.ref);
        document.put("sortKey", this.sortKey);
        document.put("shortName", this.shortName);
        document.put("mention", this.mention);
        document.put("url", this.url);
        document.put("scope", this.scope);
        document.put("version", this.version);
        document.put("updated", this.updated);
        if (this.created != null) {
            document.put("created", this.created);
        }
        if (this.author != null) {
            document.put("author", this.author.toDocument());
        }
        document.put("title", this.title);
        document.put("body", this.body);
        if (this.type != null) {
            document.put("type", this.type);
        }
        document.put("open", this.open);
        if (this.closed != null) {
            document.put("closed", this.closed);
        }
        if (this.closeReason != null) {
            document.put("closeReason", this.closeReason.text());
        }
        document.put("assignees", this.assignees);
        document.put("labels", this.labels);
        if (this.parent != null) {
            document.put("parent", this.parent);
        }
        document.put("children", this.children);
        document.put("blockedBy", this.blockedBy);
        document.put("onBoard", this.onBoard);
        document.put("archived", this.archived);
        if (this.column != null) {
            document.put("column", this.column);
        }
        document.put("movesTo", this.movesTo);
        document.put("fields", Shapes.eachValue(this.fields, each1 -> each1.toDocument()));
        document.put("fieldsSet", this.fieldsSet);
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
                .ref(this.ref)
                .sortKey(this.sortKey)
                .shortName(this.shortName)
                .mention(this.mention)
                .url(this.url)
                .scope(this.scope)
                .version(this.version)
                .updated(this.updated)
                .created(this.created)
                .author(this.author)
                .title(this.title)
                .body(this.body)
                .type(this.type)
                .open(this.open)
                .closed(this.closed)
                .closeReason(this.closeReason)
                .assignees(this.assignees)
                .labels(this.labels)
                .parent(this.parent)
                .children(this.children)
                .blockedBy(this.blockedBy)
                .onBoard(this.onBoard)
                .archived(this.archived)
                .column(this.column)
                .movesTo(this.movesTo)
                .fields(this.fields)
                .fieldsSet(this.fieldsSet);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "Issue[ref, sortKey, shortName, mention, url, scope, version, updated, created,"
                   + " author, title, body, type, open, closed, closeReason, assignees, labels,"
                   + " parent, children, blockedBy, onBoard, archived, column, movesTo, fields,"
                   + " fieldsSet]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String ref;
        private @Nullable String sortKey;
        private @Nullable String shortName;
        private @Nullable String mention;
        private @Nullable String url;
        private @Nullable String scope;
        private @Nullable String version;
        private @Nullable String updated;
        private @Nullable String created;
        private @Nullable Author author;
        private @Nullable String title;
        private @Nullable String body;
        private @Nullable String type;
        private @Nullable Boolean open;
        private @Nullable String closed;
        private @Nullable CloseReason closeReason;
        private @Nullable List<String> assignees;
        private @Nullable List<String> labels;
        private @Nullable String parent;
        private @Nullable List<String> children;
        private @Nullable List<String> blockedBy;
        private @Nullable Boolean onBoard;
        private @Nullable Boolean archived;
        private @Nullable String column;
        private @Nullable List<String> movesTo;
        private @Nullable Map<String, FieldValue> fields;
        private @Nullable Map<String, String> fieldsSet;

        private Builder() {}

        /**
         * Sets ref.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder ref(final String value) {
            this.ref = value;
            return this;
        }

        /**
         * Sets sortKey.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder sortKey(final String value) {
            this.sortKey = value;
            return this;
        }

        /**
         * Sets shortName.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder shortName(final String value) {
            this.shortName = value;
            return this;
        }

        /**
         * Sets mention.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder mention(final String value) {
            this.mention = value;
            return this;
        }

        /**
         * Sets url.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder url(final String value) {
            this.url = value;
            return this;
        }

        /**
         * Sets scope.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder scope(final String value) {
            this.scope = value;
            return this;
        }

        /**
         * Sets version.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder version(final String value) {
            this.version = value;
            return this;
        }

        /**
         * Sets updated.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder updated(final String value) {
            this.updated = value;
            return this;
        }

        /**
         * Sets created.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder created(final @Nullable String value) {
            this.created = value;
            return this;
        }

        /**
         * Sets author.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder author(final @Nullable Author value) {
            this.author = value;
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
         * Sets body.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder body(final String value) {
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
         * Sets open.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder open(final boolean value) {
            this.open = value;
            return this;
        }

        /**
         * Sets closed.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder closed(final @Nullable String value) {
            this.closed = value;
            return this;
        }

        /**
         * Sets closeReason.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder closeReason(final @Nullable CloseReason value) {
            this.closeReason = value;
            return this;
        }

        /**
         * Sets assignees.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder assignees(final List<String> value) {
            this.assignees = value;
            return this;
        }

        /**
         * Sets labels.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder labels(final List<String> value) {
            this.labels = value;
            return this;
        }

        /**
         * Sets parent.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder parent(final @Nullable String value) {
            this.parent = value;
            return this;
        }

        /**
         * Sets children.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder children(final List<String> value) {
            this.children = value;
            return this;
        }

        /**
         * Sets blockedBy.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder blockedBy(final List<String> value) {
            this.blockedBy = value;
            return this;
        }

        /**
         * Sets onBoard.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder onBoard(final boolean value) {
            this.onBoard = value;
            return this;
        }

        /**
         * Sets archived.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder archived(final boolean value) {
            this.archived = value;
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
         * Sets movesTo.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder movesTo(final List<String> value) {
            this.movesTo = value;
            return this;
        }

        /**
         * Sets fields.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder fields(final Map<String, FieldValue> value) {
            this.fields = value;
            return this;
        }

        /**
         * Sets fieldsSet.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder fieldsSet(final Map<String, String> value) {
            this.fieldsSet = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public Issue build() {
            return new Issue(
                    Objects.requireNonNull(this.ref, "ref"),
                    Objects.requireNonNull(this.sortKey, "sortKey"),
                    Objects.requireNonNull(this.shortName, "shortName"),
                    Objects.requireNonNull(this.mention, "mention"),
                    Objects.requireNonNull(this.url, "url"),
                    Objects.requireNonNull(this.scope, "scope"),
                    Objects.requireNonNull(this.version, "version"),
                    Objects.requireNonNull(this.updated, "updated"),
                    this.created,
                    this.author,
                    Objects.requireNonNull(this.title, "title"),
                    Objects.requireNonNull(this.body, "body"),
                    this.type,
                    Objects.requireNonNull(this.open, "open"),
                    this.closed,
                    this.closeReason,
                    Objects.requireNonNull(this.assignees, "assignees"),
                    Objects.requireNonNull(this.labels, "labels"),
                    this.parent,
                    Objects.requireNonNull(this.children, "children"),
                    Objects.requireNonNull(this.blockedBy, "blockedBy"),
                    Objects.requireNonNull(this.onBoard, "onBoard"),
                    Objects.requireNonNull(this.archived, "archived"),
                    this.column,
                    Objects.requireNonNull(this.movesTo, "movesTo"),
                    Objects.requireNonNull(this.fields, "fields"),
                    Objects.requireNonNull(this.fieldsSet, "fieldsSet"));
        }
    }
}
