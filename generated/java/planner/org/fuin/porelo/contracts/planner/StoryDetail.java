package org.fuin.porelo.contracts.planner;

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
 * One story with its description.
 *
 * @param version An item's own stored edit basis, opaque to the window, which compares it only for
 *     equality: two equal versions of one item mean its own stored state is unchanged. A value it
 *     takes from another item, such as a sub-issue's inherited worker or a story's state its issues
 *     give, is not part of it; neither is a comment or another item's change. 40 or 64 lower-case
 *     hexadecimal characters: a store gives a SHA-256 of the item's own stored state.
 * @param id A story's identifier, as the project's tracker or its local store names it, such as
 *     `web#502` or `NOMBA-123456`: a letter or digit first, then letters, digits, `.`, `_`, `#` and
 *     `-`, without `..`, at most 128 characters. Only the store knows its form, so a reader
 *     compares it as a whole and takes nothing out of it; the order is its `sortKey`, the short
 *     form to show its `shortName`.
 * @param shortName The shortest form in which people of the tracker name a story or an issue inside
 *     the project, such as `#502`, never cut to a width; the whole id where there is no shorter
 *     one, for a store without an adapter and in the mock mode. One line. For showing alone: it
 *     need not be unique, and nothing is looked up, stored as a reference or linked by it.
 * @param title The member title.
 * @param state One of the workflow's states; with a warning about its state, a value the workflow
 *     does not know, which the board shows in a column of its own at its end named after the value,
 *     or empty when no state can be told for it (NoState).
 * @param closedAt When the story was closed as done, the day its test passed; null while it is open
 *     or closed for another reason, or where its store keeps no such time.
 * @param priority The member priority.
 * @param leastPriority The lowest priority the story may be set to: the highest priority of its
 *     open issues before review, its sub-issues included, whatever the story's own priority is; a
 *     priority set below it is refused (MoveNotAllowed). Null when none of those issues has a
 *     priority.
 * @param size The story's size, XS to XL, given when it was estimated, or null when it has none. It
 *     is the story's own, never added up from its issues' sizes.
 * @param labels An item's labels on its tracker, in the store's order, each at most once: the topic
 *     labels and any label of the person's own, which the planner shows and keeps but never sets. A
 *     label the tracker holds whose name is no LabelName is left out here and stays on the tracker,
 *     never written. Empty where the store holds none.
 * @param link The story's web page, or null when it has none.
 * @param issues The issues the story names, in its order, then the sub-issues below them at any
 *     depth that it does not name itself, each once with its parent: a move of the story carries
 *     them.
 * @param warnings What the store could not read in the story, which the board shows beside it;
 *     empty when nothing. The story is never left out for it.
 * @param description The story's text.
 * @param descriptionFormat The format a store writes its texts in, an open name: MARKDOWN for a
 *     tracker's and the local directory store, PLAIN, or a store's own. A reader shows a format it
 *     does not know as plain text.
 * @param attachments The files attached to the story, those of its section Attachments first and
 *     then those linked elsewhere in its text, each in the text's order; empty when there are none,
 *     and on a board that takes no attachments.
 */
public record StoryDetail(
        String version,
        String id,
        String shortName,
        String title,
        String state,
        @Nullable String closedAt,
        String priority,
        @Nullable String leastPriority,
        @Nullable String size,
        List<String> labels,
        @Nullable String link,
        List<Issue> issues,
        List<ItemWarning> warnings,
        String description,
        String descriptionFormat,
        List<Attachment> attachments)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<StoryDetail> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String version = members_.required("version", Shapes.TEXT);
                        final String id = members_.required("id", Shapes.TEXT);
                        final String shortName = members_.required("shortName", Shapes.TEXT);
                        final String title = members_.required("title", Shapes.TEXT);
                        final String state = members_.required("state", Shapes.TEXT);
                        final String closedAt = members_.nullable("closedAt", Shapes.TEXT);
                        final String priority = members_.required("priority", Shapes.TEXT);
                        final String leastPriority =
                                members_.nullable("leastPriority", Shapes.TEXT);
                        final String size = members_.nullable("size", Shapes.TEXT);
                        final List<String> labels =
                                members_.required("labels", Shapes.list(Shapes.TEXT));
                        final String link = members_.nullable("link", Shapes.TEXT);
                        final List<Issue> issues =
                                members_.required("issues", Shapes.list(Issue.SHAPE));
                        final List<ItemWarning> warnings =
                                members_.required("warnings", Shapes.list(ItemWarning.SHAPE));
                        final String description = members_.required("description", Shapes.TEXT);
                        final String descriptionFormat =
                                members_.required("descriptionFormat", Shapes.TEXT);
                        final List<Attachment> attachments =
                                members_.required("attachments", Shapes.list(Attachment.SHAPE));
                        if (!members_.sound()
                                || version == null
                                || id == null
                                || shortName == null
                                || title == null
                                || state == null
                                || priority == null
                                || labels == null
                                || issues == null
                                || warnings == null
                                || description == null
                                || descriptionFormat == null
                                || attachments == null) {
                            return null;
                        }
                        return new StoryDetail(
                                version,
                                id,
                                shortName,
                                title,
                                state,
                                closedAt,
                                priority,
                                leastPriority,
                                size,
                                labels,
                                link,
                                issues,
                                warnings,
                                description,
                                descriptionFormat,
                                attachments);
                    });

    /** Refuses a missing member and copies the lists. */
    public StoryDetail {
        Objects.requireNonNull(version, "version");
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(shortName, "shortName");
        Objects.requireNonNull(title, "title");
        Objects.requireNonNull(state, "state");
        Objects.requireNonNull(priority, "priority");
        labels = List.copyOf(labels);
        issues = List.copyOf(issues);
        warnings = List.copyOf(warnings);
        Objects.requireNonNull(description, "description");
        Objects.requireNonNull(descriptionFormat, "descriptionFormat");
        attachments = List.copyOf(attachments);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<StoryDetail> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("version", this.version);
        document.put("id", this.id);
        document.put("shortName", this.shortName);
        document.put("title", this.title);
        document.put("state", this.state);
        document.put("closedAt", this.closedAt);
        document.put("priority", this.priority);
        document.put("leastPriority", this.leastPriority);
        document.put("size", this.size);
        document.put("labels", this.labels);
        document.put("link", this.link);
        document.put("issues", Shapes.each(this.issues, each1 -> each1.toDocument()));
        document.put("warnings", Shapes.each(this.warnings, each1 -> each1.toDocument()));
        document.put("description", this.description);
        document.put("descriptionFormat", this.descriptionFormat);
        document.put("attachments", Shapes.each(this.attachments, each1 -> each1.toDocument()));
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
                .version(this.version)
                .id(this.id)
                .shortName(this.shortName)
                .title(this.title)
                .state(this.state)
                .closedAt(this.closedAt)
                .priority(this.priority)
                .leastPriority(this.leastPriority)
                .size(this.size)
                .labels(this.labels)
                .link(this.link)
                .issues(this.issues)
                .warnings(this.warnings)
                .description(this.description)
                .descriptionFormat(this.descriptionFormat)
                .attachments(this.attachments);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "StoryDetail[version, id, shortName, title, state, closedAt, priority,"
                   + " leastPriority, size, labels, link, issues, warnings, description,"
                   + " descriptionFormat, attachments]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String version;
        private @Nullable String id;
        private @Nullable String shortName;
        private @Nullable String title;
        private @Nullable String state;
        private @Nullable String closedAt;
        private @Nullable String priority;
        private @Nullable String leastPriority;
        private @Nullable String size;
        private @Nullable List<String> labels;
        private @Nullable String link;
        private @Nullable List<Issue> issues;
        private @Nullable List<ItemWarning> warnings;
        private @Nullable String description;
        private @Nullable String descriptionFormat;
        private @Nullable List<Attachment> attachments;

        private Builder() {}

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
         * Sets closedAt.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder closedAt(final @Nullable String value) {
            this.closedAt = value;
            return this;
        }

        /**
         * Sets priority.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder priority(final String value) {
            this.priority = value;
            return this;
        }

        /**
         * Sets leastPriority.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder leastPriority(final @Nullable String value) {
            this.leastPriority = value;
            return this;
        }

        /**
         * Sets size.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder size(final @Nullable String value) {
            this.size = value;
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
         * Sets link.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder link(final @Nullable String value) {
            this.link = value;
            return this;
        }

        /**
         * Sets issues.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder issues(final List<Issue> value) {
            this.issues = value;
            return this;
        }

        /**
         * Sets warnings.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder warnings(final List<ItemWarning> value) {
            this.warnings = value;
            return this;
        }

        /**
         * Sets description.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder description(final String value) {
            this.description = value;
            return this;
        }

        /**
         * Sets descriptionFormat.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder descriptionFormat(final String value) {
            this.descriptionFormat = value;
            return this;
        }

        /**
         * Sets attachments.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder attachments(final List<Attachment> value) {
            this.attachments = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public StoryDetail build() {
            return new StoryDetail(
                    Objects.requireNonNull(this.version, "version"),
                    Objects.requireNonNull(this.id, "id"),
                    Objects.requireNonNull(this.shortName, "shortName"),
                    Objects.requireNonNull(this.title, "title"),
                    Objects.requireNonNull(this.state, "state"),
                    this.closedAt,
                    Objects.requireNonNull(this.priority, "priority"),
                    this.leastPriority,
                    this.size,
                    Objects.requireNonNull(this.labels, "labels"),
                    this.link,
                    Objects.requireNonNull(this.issues, "issues"),
                    Objects.requireNonNull(this.warnings, "warnings"),
                    Objects.requireNonNull(this.description, "description"),
                    Objects.requireNonNull(this.descriptionFormat, "descriptionFormat"),
                    Objects.requireNonNull(this.attachments, "attachments"));
        }
    }
}
