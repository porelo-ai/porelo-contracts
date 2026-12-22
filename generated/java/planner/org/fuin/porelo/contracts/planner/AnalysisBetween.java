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
 * An open question of one agent to another.
 *
 * @param key The member key.
 * @param from The member from.
 * @param fromTask An agent's Porelo task, absent before its start: its machine, its project on
 *     Porelo and its name, which together open its terminal.
 * @param to The member to.
 * @param toTask An agent's Porelo task, absent before its start: its machine, its project on Porelo
 *     and its name, which together open its terminal.
 * @param text The member text.
 */
public record AnalysisBetween(
        String key,
        String from,
        @Nullable AnalysisTask fromTask,
        String to,
        @Nullable AnalysisTask toTask,
        String text)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<AnalysisBetween> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String key = members_.required("key", Shapes.TEXT);
                        final String from = members_.required("from", Shapes.TEXT);
                        final AnalysisTask fromTask =
                                members_.optional("fromTask", AnalysisTask.SHAPE);
                        final String to = members_.required("to", Shapes.TEXT);
                        final AnalysisTask toTask = members_.optional("toTask", AnalysisTask.SHAPE);
                        final String text = members_.required("text", Shapes.TEXT);
                        if (!members_.sound()
                                || key == null
                                || from == null
                                || to == null
                                || text == null) {
                            return null;
                        }
                        return new AnalysisBetween(key, from, fromTask, to, toTask, text);
                    });

    /** Refuses a missing member and copies the lists. */
    public AnalysisBetween {
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(from, "from");
        Objects.requireNonNull(to, "to");
        Objects.requireNonNull(text, "text");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<AnalysisBetween> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("key", this.key);
        document.put("from", this.from);
        if (this.fromTask != null) {
            document.put("fromTask", this.fromTask.toDocument());
        }
        document.put("to", this.to);
        if (this.toTask != null) {
            document.put("toTask", this.toTask.toDocument());
        }
        document.put("text", this.text);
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
                .key(this.key)
                .from(this.from)
                .fromTask(this.fromTask)
                .to(this.to)
                .toTask(this.toTask)
                .text(this.text);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "AnalysisBetween[key, from, fromTask, to, toTask, text]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String key;
        private @Nullable String from;
        private @Nullable AnalysisTask fromTask;
        private @Nullable String to;
        private @Nullable AnalysisTask toTask;
        private @Nullable String text;

        private Builder() {}

        /**
         * Sets key.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder key(final String value) {
            this.key = value;
            return this;
        }

        /**
         * Sets from.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder from(final String value) {
            this.from = value;
            return this;
        }

        /**
         * Sets fromTask.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder fromTask(final @Nullable AnalysisTask value) {
            this.fromTask = value;
            return this;
        }

        /**
         * Sets to.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder to(final String value) {
            this.to = value;
            return this;
        }

        /**
         * Sets toTask.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder toTask(final @Nullable AnalysisTask value) {
            this.toTask = value;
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
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public AnalysisBetween build() {
            return new AnalysisBetween(
                    Objects.requireNonNull(this.key, "key"),
                    Objects.requireNonNull(this.from, "from"),
                    this.fromTask,
                    Objects.requireNonNull(this.to, "to"),
                    this.toTask,
                    Objects.requireNonNull(this.text, "text"));
        }
    }
}
