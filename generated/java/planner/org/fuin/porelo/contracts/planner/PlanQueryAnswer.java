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
 * One page of an answer over the plans and runs.
 *
 * @param revision The store's revision the answer was read at; opaque to the window, which compares
 *     it only for equality. At most 200 printable characters without spaces, however many
 *     repositories the project has, since the window sends it back as the `Last-Event-ID` header.
 * @param view The member view.
 * @param columns The member columns.
 * @param rows The rows of this page, each an array of cells in the order of `columns`; a cell is a
 *     string, a number, a boolean, null or an array of strings.
 * @param total The rows of the whole answer, not of this page.
 * @param next The next page's cursor, or null when the answer is complete.
 * @param generation The work record's generation the answer was read at.
 */
public record PlanQueryAnswer(
        String revision,
        String view,
        List<QueryColumn> columns,
        List<List<@Nullable Object>> rows,
        long total,
        @Nullable String next,
        long generation)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<PlanQueryAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String revision = members_.required("revision", Shapes.TEXT);
                        final String view = members_.required("view", Shapes.TEXT);
                        final List<QueryColumn> columns =
                                members_.required("columns", Shapes.list(QueryColumn.SHAPE));
                        final List<List<@Nullable Object>> rows =
                                members_.required(
                                        "rows", Shapes.list(Shapes.listWithNulls(Shapes.FREE)));
                        final Long total = members_.required("total", Shapes.WHOLE);
                        final String next = members_.nullable("next", Shapes.TEXT);
                        final Long generation = members_.required("generation", Shapes.WHOLE);
                        if (!members_.sound()
                                || revision == null
                                || view == null
                                || columns == null
                                || rows == null
                                || total == null
                                || generation == null) {
                            return null;
                        }
                        return new PlanQueryAnswer(
                                revision, view, columns, rows, total, next, generation);
                    });

    /** Refuses a missing member and copies the lists. */
    public PlanQueryAnswer {
        Objects.requireNonNull(revision, "revision");
        Objects.requireNonNull(view, "view");
        columns = List.copyOf(columns);
        rows = List.copyOf(rows);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PlanQueryAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("revision", this.revision);
        document.put("view", this.view);
        document.put("columns", Shapes.each(this.columns, each1 -> each1.toDocument()));
        document.put("rows", this.rows);
        document.put("total", this.total);
        document.put("next", this.next);
        document.put("generation", this.generation);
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
                .view(this.view)
                .columns(this.columns)
                .rows(this.rows)
                .total(this.total)
                .next(this.next)
                .generation(this.generation);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PlanQueryAnswer[revision, view, columns, rows, total, next, generation]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String revision;
        private @Nullable String view;
        private @Nullable List<QueryColumn> columns;
        private @Nullable List<List<@Nullable Object>> rows;
        private @Nullable Long total;
        private @Nullable String next;
        private @Nullable Long generation;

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
         * Sets view.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder view(final String value) {
            this.view = value;
            return this;
        }

        /**
         * Sets columns.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder columns(final List<QueryColumn> value) {
            this.columns = value;
            return this;
        }

        /**
         * Sets rows.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder rows(final List<List<@Nullable Object>> value) {
            this.rows = value;
            return this;
        }

        /**
         * Sets total.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder total(final long value) {
            this.total = value;
            return this;
        }

        /**
         * Sets next.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder next(final @Nullable String value) {
            this.next = value;
            return this;
        }

        /**
         * Sets generation.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder generation(final long value) {
            this.generation = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PlanQueryAnswer build() {
            return new PlanQueryAnswer(
                    Objects.requireNonNull(this.revision, "revision"),
                    Objects.requireNonNull(this.view, "view"),
                    Objects.requireNonNull(this.columns, "columns"),
                    Objects.requireNonNull(this.rows, "rows"),
                    Objects.requireNonNull(this.total, "total"),
                    this.next,
                    Objects.requireNonNull(this.generation, "generation"));
        }
    }
}
