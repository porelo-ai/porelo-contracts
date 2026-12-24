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
 * The most the tracker takes: characters of each text, and how many of the rest. For an optional
 * number left out the adapter names no limit, and the tracker's own refusal counts; attachment left
 * out says that the board takes none.
 *
 * @param title The member title.
 * @param body The member body.
 * @param comment The member comment.
 * @param children The most issues below one parent.
 * @param blockers The most blockers of one issue.
 * @param labels The most labels of one issue.
 * @param labelName The most characters of a label's name.
 * @param attachment What Attach and Fetch take; absent, the board takes no attachments.
 */
public record TextLimits(
        long title,
        long body,
        long comment,
        @Nullable Long children,
        @Nullable Long blockers,
        @Nullable Long labels,
        @Nullable Long labelName,
        @Nullable AttachmentLimits attachment)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<TextLimits> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Long title = members_.required("title", Shapes.WHOLE);
                        final Long body = members_.required("body", Shapes.WHOLE);
                        final Long comment = members_.required("comment", Shapes.WHOLE);
                        final Long children = members_.optional("children", Shapes.WHOLE);
                        final Long blockers = members_.optional("blockers", Shapes.WHOLE);
                        final Long labels = members_.optional("labels", Shapes.WHOLE);
                        final Long labelName = members_.optional("labelName", Shapes.WHOLE);
                        final AttachmentLimits attachment =
                                members_.optional("attachment", AttachmentLimits.SHAPE);
                        if (!members_.sound() || title == null || body == null || comment == null) {
                            return null;
                        }
                        return new TextLimits(
                                title,
                                body,
                                comment,
                                children,
                                blockers,
                                labels,
                                labelName,
                                attachment);
                    });

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<TextLimits> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("title", this.title);
        document.put("body", this.body);
        document.put("comment", this.comment);
        if (this.children != null) {
            document.put("children", this.children);
        }
        if (this.blockers != null) {
            document.put("blockers", this.blockers);
        }
        if (this.labels != null) {
            document.put("labels", this.labels);
        }
        if (this.labelName != null) {
            document.put("labelName", this.labelName);
        }
        if (this.attachment != null) {
            document.put("attachment", this.attachment.toDocument());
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
                .title(this.title)
                .body(this.body)
                .comment(this.comment)
                .children(this.children)
                .blockers(this.blockers)
                .labels(this.labels)
                .labelName(this.labelName)
                .attachment(this.attachment);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "TextLimits[title, body, comment, children, blockers, labels, labelName,"
                   + " attachment]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable Long title;
        private @Nullable Long body;
        private @Nullable Long comment;
        private @Nullable Long children;
        private @Nullable Long blockers;
        private @Nullable Long labels;
        private @Nullable Long labelName;
        private @Nullable AttachmentLimits attachment;

        private Builder() {}

        /**
         * Sets title.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder title(final long value) {
            this.title = value;
            return this;
        }

        /**
         * Sets body.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder body(final long value) {
            this.body = value;
            return this;
        }

        /**
         * Sets comment.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder comment(final long value) {
            this.comment = value;
            return this;
        }

        /**
         * Sets children.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder children(final @Nullable Long value) {
            this.children = value;
            return this;
        }

        /**
         * Sets blockers.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder blockers(final @Nullable Long value) {
            this.blockers = value;
            return this;
        }

        /**
         * Sets labels.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder labels(final @Nullable Long value) {
            this.labels = value;
            return this;
        }

        /**
         * Sets labelName.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder labelName(final @Nullable Long value) {
            this.labelName = value;
            return this;
        }

        /**
         * Sets attachment.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder attachment(final @Nullable AttachmentLimits value) {
            this.attachment = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public TextLimits build() {
            return new TextLimits(
                    Objects.requireNonNull(this.title, "title"),
                    Objects.requireNonNull(this.body, "body"),
                    Objects.requireNonNull(this.comment, "comment"),
                    this.children,
                    this.blockers,
                    this.labels,
                    this.labelName,
                    this.attachment);
        }
    }
}
