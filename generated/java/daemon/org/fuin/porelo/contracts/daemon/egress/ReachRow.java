package org.fuin.porelo.contracts.daemon.egress;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * One thing a task can reach, hold, spend or produce, and what bounds it.
 *
 * @param part Which of the four questions a ReachRow answers. - `REACH`: What a task can connect
 *     to. - `HOLD`: What a task has in its hands. - `SPEND`: What a task can use up. - `PRODUCE`:
 *     What a task can leave behind.
 * @param subject What is bounded, as the page "How far a task can get" names it. Markdown.
 * @param bound The bound, in the page's words, with every number read off the code that enforces
 *     it. Markdown.
 * @param kind What kind of guard a ReachRow is. - `CONTROL`: Holds even against an agent that tries
 *     to get round it. - `ACCIDENT_CATCHER`: Stops the ordinary mistake and nothing more. Never
 *     render it as containment. - `NOT_BOUNDED`: A path left open on purpose or by nature, named so
 *     nobody counts it as closed.
 * @param machine What this machine's own setting adds to the bound. Absent where nothing on the
 *     machine decides.
 * @param task With a task asked about, its own bound where its run was widened or narrowed, or its
 *     clearance mode answers differently. Absent where the task has the machine's bound.
 */
public record ReachRow(
        String part,
        String subject,
        String bound,
        String kind,
        @Nullable String machine,
        @Nullable String task)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<ReachRow> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String part = members_.required("part", Shapes.TEXT);
                        final String subject = members_.required("subject", Shapes.TEXT);
                        final String bound = members_.required("bound", Shapes.TEXT);
                        final String kind = members_.required("kind", Shapes.TEXT);
                        final String machine = members_.optional("machine", Shapes.TEXT);
                        final String task = members_.optional("task", Shapes.TEXT);
                        if (!members_.sound()
                                || part == null
                                || subject == null
                                || bound == null
                                || kind == null) {
                            return null;
                        }
                        return new ReachRow(part, subject, bound, kind, machine, task);
                    });

    /** Refuses a missing member and copies the lists. */
    public ReachRow {
        Objects.requireNonNull(part, "part");
        Objects.requireNonNull(subject, "subject");
        Objects.requireNonNull(bound, "bound");
        Objects.requireNonNull(kind, "kind");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ReachRow> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("part", this.part);
        document.put("subject", this.subject);
        document.put("bound", this.bound);
        document.put("kind", this.kind);
        if (this.machine != null) {
            document.put("machine", this.machine);
        }
        if (this.task != null) {
            document.put("task", this.task);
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
                .part(this.part)
                .subject(this.subject)
                .bound(this.bound)
                .kind(this.kind)
                .machine(this.machine)
                .task(this.task);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ReachRow[part, subject, bound, kind, machine, task]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String part;
        private @Nullable String subject;
        private @Nullable String bound;
        private @Nullable String kind;
        private @Nullable String machine;
        private @Nullable String task;

        private Builder() {}

        /**
         * Sets part.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder part(final String value) {
            this.part = value;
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
         * Sets bound.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder bound(final String value) {
            this.bound = value;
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
         * Sets machine.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder machine(final @Nullable String value) {
            this.machine = value;
            return this;
        }

        /**
         * Sets task.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder task(final @Nullable String value) {
            this.task = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ReachRow build() {
            return new ReachRow(
                    Objects.requireNonNull(this.part, "part"),
                    Objects.requireNonNull(this.subject, "subject"),
                    Objects.requireNonNull(this.bound, "bound"),
                    Objects.requireNonNull(this.kind, "kind"),
                    this.machine,
                    this.task);
        }
    }
}
