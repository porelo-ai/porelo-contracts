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
 * One issue with its text and sub-issues.
 *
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
 * @param shortName The shortest form in which people of the tracker name a story or an issue inside
 *     the project, such as `#502`, never cut to a width; the whole id where there is no shorter
 *     one, for a store without an adapter and in the mock mode. One line. For showing alone: it
 *     need not be unique, and nothing is looked up, stored as a reference or linked by it.
 * @param repository The name of a project or a repository.
 * @param title The member title.
 * @param state One of the workflow's states; with a warning about its state, a value the workflow
 *     does not know, which the board shows in a column of its own at its end named after the value.
 * @param stateSince When the issue entered its state, from its store: the time of the project's
 *     Status value on GitHub. Null when its store cannot tell, as the Git and local stores cannot,
 *     never the time it was read, a file's time or a guess.
 * @param size The issue's size, or null when it has none.
 * @param priority The issue's priority, Highest to Lowest; absent when the store holds none, or one
 *     outside them, which the issue's warnings then name.
 * @param labels An item's labels on its tracker, in the store's order, each at most once: the topic
 *     labels and any label of the person's own, which the planner shows and keeps but never sets. A
 *     label the tracker holds whose name is no LabelName is left out here and stays on the tracker,
 *     never written. Empty where the store holds none.
 * @param minutesLeft For an issue left to build, the minutes expected of it less those its work
 *     took so far, never below zero; what it took is its Minutes field as the store holds it.
 *     Expected is its estimate; without one, the median minutes of the finished issues of its size
 *     in its repository, from at least five of them; with fewer, that median over every repository,
 *     from at least five; with fewer still, the project's starting figure for the size. Null when
 *     it is not left to build or nothing gives an expectation.
 * @param blockedBy The issues of the board blocking it.
 * @param waitsOn The issues blocking it that the board does not hold, such as those of a repository
 *     outside the project. No building work is offered for it while any of them, or any of its
 *     board blockers, is not done; analysis, estimation and every other work take it like any
 *     other. A board blocker is done once it stands in the review state or in a closed state, and
 *     holds again once it is back in rework; a wait outside the board is done only once its tracker
 *     closed it. Work already started goes on. Empty when there are none.
 * @param parent The issue this one is a sub-issue of, or null.
 * @param link The issue's web page, or null when it has none.
 * @param worker Who works it. A head that names none is worked by an agent; a sub-issue is worked
 *     as its parent is.
 * @param warnings What the store could not read in the issue, which the board shows beside it;
 *     empty when nothing. The issue is never left out for it.
 * @param text The issue's text.
 * @param textFormat The format a store writes its texts in, an open name: MARKDOWN for a tracker's
 *     and the local directory store, PLAIN, or a store's own. A reader shows a format it does not
 *     know as plain text.
 * @param subIssues The member subIssues.
 * @param whatMustBeTrue The issue's What must be true paragraph; absent when the text has none.
 * @param attachments The files attached to the issue, those of its section Attachments first and
 *     then those linked elsewhere in its text, each in the text's order; empty when there are none,
 *     and on a board that takes no attachments.
 */
public record IssueDetail(
        String version,
        String id,
        String shortName,
        String repository,
        String title,
        String state,
        @Nullable String stateSince,
        @Nullable String size,
        @Nullable String priority,
        List<String> labels,
        @Nullable Double minutesLeft,
        List<String> blockedBy,
        List<Wait> waitsOn,
        @Nullable String parent,
        @Nullable String link,
        String worker,
        List<ItemWarning> warnings,
        String text,
        String textFormat,
        List<String> subIssues,
        @Nullable String whatMustBeTrue,
        List<Attachment> attachments)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<IssueDetail> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String version = members_.required("version", Shapes.TEXT);
                        final String id = members_.required("id", Shapes.TEXT);
                        final String shortName = members_.required("shortName", Shapes.TEXT);
                        final String repository = members_.required("repository", Shapes.TEXT);
                        final String title = members_.required("title", Shapes.TEXT);
                        final String state = members_.required("state", Shapes.TEXT);
                        final String stateSince = members_.nullable("stateSince", Shapes.TEXT);
                        final String size = members_.nullable("size", Shapes.TEXT);
                        final String priority = members_.optional("priority", Shapes.TEXT);
                        final List<String> labels =
                                members_.required("labels", Shapes.list(Shapes.TEXT));
                        final Double minutesLeft = members_.nullable("minutesLeft", Shapes.NUMBER);
                        final List<String> blockedBy =
                                members_.required("blockedBy", Shapes.list(Shapes.TEXT));
                        final List<Wait> waitsOn =
                                members_.required("waitsOn", Shapes.list(Wait.SHAPE));
                        final String parent = members_.nullable("parent", Shapes.TEXT);
                        final String link = members_.nullable("link", Shapes.TEXT);
                        final String worker = members_.required("worker", Shapes.TEXT);
                        final List<ItemWarning> warnings =
                                members_.required("warnings", Shapes.list(ItemWarning.SHAPE));
                        final String text = members_.required("text", Shapes.TEXT);
                        final String textFormat = members_.required("textFormat", Shapes.TEXT);
                        final List<String> subIssues =
                                members_.required("subIssues", Shapes.list(Shapes.TEXT));
                        final String whatMustBeTrue =
                                members_.optional("whatMustBeTrue", Shapes.TEXT);
                        final List<Attachment> attachments =
                                members_.required("attachments", Shapes.list(Attachment.SHAPE));
                        if (!members_.sound()
                                || version == null
                                || id == null
                                || shortName == null
                                || repository == null
                                || title == null
                                || state == null
                                || labels == null
                                || blockedBy == null
                                || waitsOn == null
                                || worker == null
                                || warnings == null
                                || text == null
                                || textFormat == null
                                || subIssues == null
                                || attachments == null) {
                            return null;
                        }
                        return new IssueDetail(
                                version,
                                id,
                                shortName,
                                repository,
                                title,
                                state,
                                stateSince,
                                size,
                                priority,
                                labels,
                                minutesLeft,
                                blockedBy,
                                waitsOn,
                                parent,
                                link,
                                worker,
                                warnings,
                                text,
                                textFormat,
                                subIssues,
                                whatMustBeTrue,
                                attachments);
                    });

    /** Refuses a missing member and copies the lists. */
    public IssueDetail {
        Objects.requireNonNull(version, "version");
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(shortName, "shortName");
        Objects.requireNonNull(repository, "repository");
        Objects.requireNonNull(title, "title");
        Objects.requireNonNull(state, "state");
        labels = List.copyOf(labels);
        blockedBy = List.copyOf(blockedBy);
        waitsOn = List.copyOf(waitsOn);
        Objects.requireNonNull(worker, "worker");
        warnings = List.copyOf(warnings);
        Objects.requireNonNull(text, "text");
        Objects.requireNonNull(textFormat, "textFormat");
        subIssues = List.copyOf(subIssues);
        attachments = List.copyOf(attachments);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<IssueDetail> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("version", this.version);
        document.put("id", this.id);
        document.put("shortName", this.shortName);
        document.put("repository", this.repository);
        document.put("title", this.title);
        document.put("state", this.state);
        document.put("stateSince", this.stateSince);
        document.put("size", this.size);
        if (this.priority != null) {
            document.put("priority", this.priority);
        }
        document.put("labels", this.labels);
        document.put("minutesLeft", this.minutesLeft);
        document.put("blockedBy", this.blockedBy);
        document.put("waitsOn", Shapes.each(this.waitsOn, each1 -> each1.toDocument()));
        document.put("parent", this.parent);
        document.put("link", this.link);
        document.put("worker", this.worker);
        document.put("warnings", Shapes.each(this.warnings, each1 -> each1.toDocument()));
        document.put("text", this.text);
        document.put("textFormat", this.textFormat);
        document.put("subIssues", this.subIssues);
        if (this.whatMustBeTrue != null) {
            document.put("whatMustBeTrue", this.whatMustBeTrue);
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
                .version(this.version)
                .id(this.id)
                .shortName(this.shortName)
                .repository(this.repository)
                .title(this.title)
                .state(this.state)
                .stateSince(this.stateSince)
                .size(this.size)
                .priority(this.priority)
                .labels(this.labels)
                .minutesLeft(this.minutesLeft)
                .blockedBy(this.blockedBy)
                .waitsOn(this.waitsOn)
                .parent(this.parent)
                .link(this.link)
                .worker(this.worker)
                .warnings(this.warnings)
                .text(this.text)
                .textFormat(this.textFormat)
                .subIssues(this.subIssues)
                .whatMustBeTrue(this.whatMustBeTrue)
                .attachments(this.attachments);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "IssueDetail[version, id, shortName, repository, title, state, stateSince, size,"
                   + " priority, labels, minutesLeft, blockedBy, waitsOn, parent, link, worker,"
                   + " warnings, text, textFormat, subIssues, whatMustBeTrue, attachments]";
    }

    /** The words {@code worker} has today; a reader passes over one it does not know. */
    public static final class WorkerWords {
        /** AGENT. */
        public static final String AGENT = "AGENT";

        /** MANUAL. */
        public static final String MANUAL = "MANUAL";

        private WorkerWords() {
            throw new UnsupportedOperationException("Utility class");
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String version;
        private @Nullable String id;
        private @Nullable String shortName;
        private @Nullable String repository;
        private @Nullable String title;
        private @Nullable String state;
        private @Nullable String stateSince;
        private @Nullable String size;
        private @Nullable String priority;
        private @Nullable List<String> labels;
        private @Nullable Double minutesLeft;
        private @Nullable List<String> blockedBy;
        private @Nullable List<Wait> waitsOn;
        private @Nullable String parent;
        private @Nullable String link;
        private @Nullable String worker;
        private @Nullable List<ItemWarning> warnings;
        private @Nullable String text;
        private @Nullable String textFormat;
        private @Nullable List<String> subIssues;
        private @Nullable String whatMustBeTrue;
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
         * Sets stateSince.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder stateSince(final @Nullable String value) {
            this.stateSince = value;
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
         * Sets minutesLeft.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder minutesLeft(final @Nullable Double value) {
            this.minutesLeft = value;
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
         * Sets waitsOn.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder waitsOn(final List<Wait> value) {
            this.waitsOn = value;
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
         * Sets text.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder text(final String value) {
            this.text = value;
            return this;
        }

        /**
         * Sets textFormat.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder textFormat(final String value) {
            this.textFormat = value;
            return this;
        }

        /**
         * Sets subIssues.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder subIssues(final List<String> value) {
            this.subIssues = value;
            return this;
        }

        /**
         * Sets whatMustBeTrue.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder whatMustBeTrue(final @Nullable String value) {
            this.whatMustBeTrue = value;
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
        public IssueDetail build() {
            return new IssueDetail(
                    Objects.requireNonNull(this.version, "version"),
                    Objects.requireNonNull(this.id, "id"),
                    Objects.requireNonNull(this.shortName, "shortName"),
                    Objects.requireNonNull(this.repository, "repository"),
                    Objects.requireNonNull(this.title, "title"),
                    Objects.requireNonNull(this.state, "state"),
                    this.stateSince,
                    this.size,
                    this.priority,
                    Objects.requireNonNull(this.labels, "labels"),
                    this.minutesLeft,
                    Objects.requireNonNull(this.blockedBy, "blockedBy"),
                    Objects.requireNonNull(this.waitsOn, "waitsOn"),
                    this.parent,
                    this.link,
                    Objects.requireNonNull(this.worker, "worker"),
                    Objects.requireNonNull(this.warnings, "warnings"),
                    Objects.requireNonNull(this.text, "text"),
                    Objects.requireNonNull(this.textFormat, "textFormat"),
                    Objects.requireNonNull(this.subIssues, "subIssues"),
                    this.whatMustBeTrue,
                    Objects.requireNonNull(this.attachments, "attachments"));
        }
    }
}
