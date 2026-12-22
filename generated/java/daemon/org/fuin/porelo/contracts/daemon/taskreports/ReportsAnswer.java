package org.fuin.porelo.contracts.daemon.taskreports;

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
 * The answer of Reports.
 *
 * @param reports The member reports.
 * @param last The member last.
 * @param more The member more.
 */
public record ReportsAnswer(List<TaskReport> reports, long last, boolean more)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<ReportsAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<TaskReport> reports =
                                members_.required("reports", Shapes.list(TaskReport.SHAPE));
                        final Long last = members_.required("last", Shapes.WHOLE);
                        final Boolean more = members_.required("more", Shapes.TRUTH);
                        if (!members_.sound() || reports == null || last == null || more == null) {
                            return null;
                        }
                        return new ReportsAnswer(reports, last, more);
                    });

    /** Refuses a missing member and copies the lists. */
    public ReportsAnswer {
        reports = List.copyOf(reports);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ReportsAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("reports", Shapes.each(this.reports, each1 -> each1.toDocument()));
        document.put("last", this.last);
        document.put("more", this.more);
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
        return new Builder().reports(this.reports).last(this.last).more(this.more);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ReportsAnswer[reports, last, more]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<TaskReport> reports;
        private @Nullable Long last;
        private @Nullable Boolean more;

        private Builder() {}

        /**
         * Sets reports.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder reports(final List<TaskReport> value) {
            this.reports = value;
            return this;
        }

        /**
         * Sets last.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder last(final long value) {
            this.last = value;
            return this;
        }

        /**
         * Sets more.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder more(final boolean value) {
            this.more = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ReportsAnswer build() {
            return new ReportsAnswer(
                    Objects.requireNonNull(this.reports, "reports"),
                    Objects.requireNonNull(this.last, "last"),
                    Objects.requireNonNull(this.more, "more"));
        }
    }
}
