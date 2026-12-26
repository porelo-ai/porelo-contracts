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
 * One issue with its fields and its text by parts.
 *
 * @param revision The store's revision the answer was read at; opaque to the window, which compares
 *     it only for equality. At most 200 printable characters without spaces, however many
 *     repositories the project has, since the window sends it back as the `Last-Event-ID` header.
 * @param version An item's own stored edit basis, opaque to the window, which compares it only for
 *     equality: two equal versions of one item mean its own stored state is unchanged. A value it
 *     takes from another item, such as a sub-issue's inherited worker or a story's state its issues
 *     give, is not part of it; neither is a comment or another item's change. 40 or 64 lower-case
 *     hexadecimal characters: a store gives a SHA-256 of the item's own stored state.
 * @param id An issue's identifier, as the project's tracker or its local store names it, such as
 *     `web#502` or `NOMBA-123456`: a letter or digit first, then letters, digits, `.`, `_`, `#` and
 *     `-`, without `..`, at most 128 characters. Only the store knows its form, so a reader
 *     compares it as a whole and takes nothing out of it; the order is its `sortKey`, the short
 *     form to show its `shortName`.
 * @param repository The name of a project or a repository.
 * @param title The member title.
 * @param state The member state.
 * @param size The member size.
 * @param priority The member priority.
 * @param worker The member worker.
 * @param story The story that names the issue, or null when none does.
 * @param blockedBy The member blockedBy.
 * @param parts The text's parts, or null when its sections cannot be told apart for certain.
 * @param sections Sections under the person's own second-level headings, by heading without the two
 *     hashes; no named part, Also needs or Attachments is included. Only ATX headings (`##
 *     Heading`) are listed: a heading underlined with dashes, or one a text edit cannot name (such
 *     as one holding `#`, or over 120 characters), is left out and stays as written. Null when the
 *     text cannot be split unambiguously.
 * @param paragraphs The loose paragraphs in body order, above the first heading of the first or
 *     second level, without a lead and excluding covers; text after a first-level heading is not
 *     among them. Each is the exact text to name in setIssueText, keeping the body's own line
 *     endings inside it (CRLF in a CRLF body), without its final line ending. Null when the text
 *     cannot be split unambiguously.
 * @param text The whole text, given only when its parts are null.
 * @param fault The first thing to repair, given only when the parts are null.
 * @param attachments The files attached to the issue, as getIssue answers them, also when the parts
 *     are null.
 */
public record IssueParts(
        String revision,
        String version,
        String id,
        String repository,
        String title,
        String state,
        @Nullable String size,
        @Nullable String priority,
        String worker,
        @Nullable String story,
        List<String> blockedBy,
        @Nullable TextParts parts,
        @Nullable Map<String, String> sections,
        @Nullable List<String> paragraphs,
        @Nullable String text,
        @Nullable String fault,
        List<Attachment> attachments)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<IssueParts> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String revision = members_.required("revision", Shapes.TEXT);
                        final String version = members_.required("version", Shapes.TEXT);
                        final String id = members_.required("id", Shapes.TEXT);
                        final String repository = members_.required("repository", Shapes.TEXT);
                        final String title = members_.required("title", Shapes.TEXT);
                        final String state = members_.required("state", Shapes.TEXT);
                        final String size = members_.nullable("size", Shapes.TEXT);
                        final String priority = members_.nullable("priority", Shapes.TEXT);
                        final String worker = members_.required("worker", Shapes.TEXT);
                        final String story = members_.nullable("story", Shapes.TEXT);
                        final List<String> blockedBy =
                                members_.required("blockedBy", Shapes.list(Shapes.TEXT));
                        final TextParts parts = members_.nullable("parts", TextParts.SHAPE);
                        final Map<String, String> sections =
                                members_.nullable("sections", Shapes.map(Shapes.TEXT));
                        final List<String> paragraphs =
                                members_.nullable("paragraphs", Shapes.list(Shapes.TEXT));
                        final String text = members_.optional("text", Shapes.TEXT);
                        final String fault = members_.optional("fault", Shapes.TEXT);
                        final List<Attachment> attachments =
                                members_.required("attachments", Shapes.list(Attachment.SHAPE));
                        if (!members_.sound()
                                || revision == null
                                || version == null
                                || id == null
                                || repository == null
                                || title == null
                                || state == null
                                || worker == null
                                || blockedBy == null
                                || attachments == null) {
                            return null;
                        }
                        return new IssueParts(
                                revision,
                                version,
                                id,
                                repository,
                                title,
                                state,
                                size,
                                priority,
                                worker,
                                story,
                                blockedBy,
                                parts,
                                sections,
                                paragraphs,
                                text,
                                fault,
                                attachments);
                    });

    /** Refuses a missing member and copies the lists. */
    public IssueParts {
        Objects.requireNonNull(revision, "revision");
        Objects.requireNonNull(version, "version");
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(repository, "repository");
        Objects.requireNonNull(title, "title");
        Objects.requireNonNull(state, "state");
        Objects.requireNonNull(worker, "worker");
        blockedBy = List.copyOf(blockedBy);
        sections = sections == null ? null : Shapes.copy(sections);
        paragraphs = paragraphs == null ? null : List.copyOf(paragraphs);
        attachments = List.copyOf(attachments);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<IssueParts> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("revision", this.revision);
        document.put("version", this.version);
        document.put("id", this.id);
        document.put("repository", this.repository);
        document.put("title", this.title);
        document.put("state", this.state);
        document.put("size", this.size);
        document.put("priority", this.priority);
        document.put("worker", this.worker);
        document.put("story", this.story);
        document.put("blockedBy", this.blockedBy);
        document.put("parts", this.parts == null ? null : this.parts.toDocument());
        document.put("sections", this.sections);
        document.put("paragraphs", this.paragraphs);
        if (this.text != null) {
            document.put("text", this.text);
        }
        if (this.fault != null) {
            document.put("fault", this.fault);
        }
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
                .revision(this.revision)
                .version(this.version)
                .id(this.id)
                .repository(this.repository)
                .title(this.title)
                .state(this.state)
                .size(this.size)
                .priority(this.priority)
                .worker(this.worker)
                .story(this.story)
                .blockedBy(this.blockedBy)
                .parts(this.parts)
                .sections(this.sections)
                .paragraphs(this.paragraphs)
                .text(this.text)
                .fault(this.fault)
                .attachments(this.attachments);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "IssueParts[revision, version, id, repository, title, state, size, priority, worker,"
                   + " story, blockedBy, parts, sections, paragraphs, text, fault, attachments]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String revision;
        private @Nullable String version;
        private @Nullable String id;
        private @Nullable String repository;
        private @Nullable String title;
        private @Nullable String state;
        private @Nullable String size;
        private @Nullable String priority;
        private @Nullable String worker;
        private @Nullable String story;
        private @Nullable List<String> blockedBy;
        private @Nullable TextParts parts;
        private @Nullable Map<String, String> sections;
        private @Nullable List<String> paragraphs;
        private @Nullable String text;
        private @Nullable String fault;
        private @Nullable List<Attachment> attachments;

        private Builder() {}

        /**
         * Sets revision.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder revision(final String value) {
            this.revision = value;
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
         * Sets priority.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder priority(final @Nullable String value) {
            this.priority = value;
            return this;
        }

        /**
         * Sets worker.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder worker(final String value) {
            this.worker = value;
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
         * Sets parts.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder parts(final @Nullable TextParts value) {
            this.parts = value;
            return this;
        }

        /**
         * Sets sections.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder sections(final @Nullable Map<String, String> value) {
            this.sections = value;
            return this;
        }

        /**
         * Sets paragraphs.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder paragraphs(final @Nullable List<String> value) {
            this.paragraphs = value;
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
         * Sets fault.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder fault(final @Nullable String value) {
            this.fault = value;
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
        public IssueParts build() {
            return new IssueParts(
                    Objects.requireNonNull(this.revision, "revision"),
                    Objects.requireNonNull(this.version, "version"),
                    Objects.requireNonNull(this.id, "id"),
                    Objects.requireNonNull(this.repository, "repository"),
                    Objects.requireNonNull(this.title, "title"),
                    Objects.requireNonNull(this.state, "state"),
                    this.size,
                    this.priority,
                    Objects.requireNonNull(this.worker, "worker"),
                    this.story,
                    Objects.requireNonNull(this.blockedBy, "blockedBy"),
                    this.parts,
                    this.sections,
                    this.paragraphs,
                    this.text,
                    this.fault,
                    Objects.requireNonNull(this.attachments, "attachments"));
        }
    }
}
