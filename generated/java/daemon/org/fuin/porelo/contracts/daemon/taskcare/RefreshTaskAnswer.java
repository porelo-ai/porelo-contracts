package org.fuin.porelo.contracts.daemon.taskcare;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The answer of RefreshTask.
 *
 * @param outcome The member outcome.
 * @param moved The member moved.
 * @param detail The member detail.
 * @param told The member told.
 */
public record RefreshTaskAnswer(
        String outcome, Map<String, String> moved, String detail, boolean told)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<RefreshTaskAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String outcome = members_.required("outcome", Shapes.TEXT);
                        final Map<String, String> moved =
                                members_.required("moved", Shapes.map(Shapes.TEXT));
                        final String detail = members_.required("detail", Shapes.TEXT);
                        final Boolean told = members_.required("told", Shapes.TRUTH);
                        if (!members_.sound()
                                || outcome == null
                                || moved == null
                                || detail == null
                                || told == null) {
                            return null;
                        }
                        return new RefreshTaskAnswer(outcome, moved, detail, told);
                    });

    /** Refuses a missing member and copies the lists. */
    public RefreshTaskAnswer {
        Objects.requireNonNull(outcome, "outcome");
        moved = Shapes.copy(moved);
        Objects.requireNonNull(detail, "detail");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<RefreshTaskAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("outcome", this.outcome);
        document.put("moved", this.moved);
        document.put("detail", this.detail);
        document.put("told", this.told);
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
                .outcome(this.outcome)
                .moved(this.moved)
                .detail(this.detail)
                .told(this.told);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "RefreshTaskAnswer[outcome, moved, detail, told]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String outcome;
        private @Nullable Map<String, String> moved;
        private @Nullable String detail;
        private @Nullable Boolean told;

        private Builder() {}

        /**
         * Sets outcome.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder outcome(final String value) {
            this.outcome = value;
            return this;
        }

        /**
         * Sets moved.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder moved(final Map<String, String> value) {
            this.moved = value;
            return this;
        }

        /**
         * Sets detail.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder detail(final String value) {
            this.detail = value;
            return this;
        }

        /**
         * Sets told.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder told(final boolean value) {
            this.told = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public RefreshTaskAnswer build() {
            return new RefreshTaskAnswer(
                    Objects.requireNonNull(this.outcome, "outcome"),
                    Objects.requireNonNull(this.moved, "moved"),
                    Objects.requireNonNull(this.detail, "detail"),
                    Objects.requireNonNull(this.told, "told"));
        }
    }
}
