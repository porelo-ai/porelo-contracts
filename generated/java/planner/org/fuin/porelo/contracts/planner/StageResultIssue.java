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
 * One issue's entry of a readiness check; ready is required.
 *
 * @param id An issue's identifier, as the project's tracker or its local store names it, such as
 *     `web#502` or `NOMBA-123456`: a letter or digit first, then letters, digits, `.`, `_`, `#` and
 *     `-`, without `..`, at most 128 characters. Only the store knows its form, so a reader
 *     compares it as a whole and takes nothing out of it; the order is its `sortKey`, the short
 *     form to show its `shortName`.
 * @param ready Whether the issue names a plan, a size and its blockers, or that it has none.
 * @param lacks What an issue not ready lacks.
 * @param why One line why the issue is not ready, kept beside it.
 */
public record StageResultIssue(
        String id,
        @Nullable Boolean ready,
        @Nullable List<StageResultLack> lacks,
        @Nullable String why)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<StageResultIssue> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String id = members_.required("id", Shapes.TEXT);
                        final Boolean ready = members_.optional("ready", Shapes.TRUTH);
                        final List<StageResultLack> lacks =
                                members_.optional(
                                        "lacks", Shapes.list(Shapes.word(StageResultLack::of)));
                        final String why = members_.optional("why", Shapes.TEXT);
                        if (!members_.sound() || id == null) {
                            return null;
                        }
                        return new StageResultIssue(id, ready, lacks, why);
                    });

    /** Refuses a missing member and copies the lists. */
    public StageResultIssue {
        Objects.requireNonNull(id, "id");
        lacks = lacks == null ? null : List.copyOf(lacks);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<StageResultIssue> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("id", this.id);
        if (this.ready != null) {
            document.put("ready", this.ready);
        }
        if (this.lacks != null) {
            document.put("lacks", Shapes.each(this.lacks, each1 -> each1.text()));
        }
        if (this.why != null) {
            document.put("why", this.why);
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
        return new Builder().id(this.id).ready(this.ready).lacks(this.lacks).why(this.why);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "StageResultIssue[id, ready, lacks, why]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String id;
        private @Nullable Boolean ready;
        private @Nullable List<StageResultLack> lacks;
        private @Nullable String why;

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
         * Sets ready.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder ready(final @Nullable Boolean value) {
            this.ready = value;
            return this;
        }

        /**
         * Sets lacks.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder lacks(final @Nullable List<StageResultLack> value) {
            this.lacks = value;
            return this;
        }

        /**
         * Sets why.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder why(final @Nullable String value) {
            this.why = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public StageResultIssue build() {
            return new StageResultIssue(
                    Objects.requireNonNull(this.id, "id"), this.ready, this.lacks, this.why);
        }
    }
}
