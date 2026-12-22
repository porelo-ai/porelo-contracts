package org.fuin.porelo.contracts.daemon.taskreports;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * Something a task reported back to whoever started it: plain text, numbered per task.
 *
 * @param seq The task's own sequence, 1, 2, ...; never reused, also after the task is removed.
 * @param kind One line the caller's brief asks for; Porelo passes it through unread and never
 *     checks it.
 * @param text At most 65,536 characters; it may hold line breaks.
 * @param at When the host kept it, ISO-8601 UTC.
 */
public record TaskReport(long seq, String kind, String text, String at) implements WireRecord {

    /** How it is read. */
    public static final Shape<TaskReport> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Long seq = members_.required("seq", Shapes.WHOLE);
                        final String kind = members_.required("kind", Shapes.TEXT);
                        final String text = members_.required("text", Shapes.TEXT);
                        final String at = members_.required("at", Shapes.TEXT);
                        if (!members_.sound()
                                || seq == null
                                || kind == null
                                || text == null
                                || at == null) {
                            return null;
                        }
                        return new TaskReport(seq, kind, text, at);
                    });

    /** Refuses a missing member and copies the lists. */
    public TaskReport {
        Objects.requireNonNull(kind, "kind");
        Objects.requireNonNull(text, "text");
        Objects.requireNonNull(at, "at");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<TaskReport> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("seq", this.seq);
        document.put("kind", this.kind);
        document.put("text", this.text);
        document.put("at", this.at);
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
        return new Builder().seq(this.seq).kind(this.kind).text(this.text).at(this.at);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "TaskReport[seq, kind, text, at]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable Long seq;
        private @Nullable String kind;
        private @Nullable String text;
        private @Nullable String at;

        private Builder() {}

        /**
         * Sets seq.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder seq(final long value) {
            this.seq = value;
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
         * Sets at.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder at(final String value) {
            this.at = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public TaskReport build() {
            return new TaskReport(
                    Objects.requireNonNull(this.seq, "seq"),
                    Objects.requireNonNull(this.kind, "kind"),
                    Objects.requireNonNull(this.text, "text"),
                    Objects.requireNonNull(this.at, "at"));
        }
    }
}
