package org.fuin.porelo.contracts.daemon.egress;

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
 * The answer of NarrowTask.
 *
 * @param outcome NARROWED taken back from the run; with RUN_AND_PROJECT detail says what to write
 *     PREVIEWED what it would take back, having changed nothing NO_CHANGE none of these names is
 *     granted to this run NOT_RUNNING no such task, or it is not up NO_PROJECT_FILE the RUN was
 *     narrowed and no section can be said; NOT a failure FAILED the run could not be narrowed;
 *     detail says why
 * @param closes Names taken back, in the order they were asked for.
 * @param addresses How many addresses came out of the firewall. Zero with a non-empty 'closes' is a
 *     real state: the name was granted and the container never reached it, so nothing was in the
 *     set.
 * @param persisted Always false: Porelo changes no project file. With RUN_AND_PROJECT, detail holds
 *     what to write.
 * @param detail Why it was refused or what went wrong. "" otherwise.
 */
public record NarrowTaskAnswer(
        String outcome, List<String> closes, long addresses, boolean persisted, String detail)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<NarrowTaskAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String outcome = members_.required("outcome", Shapes.TEXT);
                        final List<String> closes =
                                members_.required("closes", Shapes.list(Shapes.TEXT));
                        final Long addresses = members_.required("addresses", Shapes.WHOLE);
                        final Boolean persisted = members_.required("persisted", Shapes.TRUTH);
                        final String detail = members_.required("detail", Shapes.TEXT);
                        if (!members_.sound()
                                || outcome == null
                                || closes == null
                                || addresses == null
                                || persisted == null
                                || detail == null) {
                            return null;
                        }
                        return new NarrowTaskAnswer(outcome, closes, addresses, persisted, detail);
                    });

    /** Refuses a missing member and copies the lists. */
    public NarrowTaskAnswer {
        Objects.requireNonNull(outcome, "outcome");
        closes = List.copyOf(closes);
        Objects.requireNonNull(detail, "detail");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<NarrowTaskAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("outcome", this.outcome);
        document.put("closes", this.closes);
        document.put("addresses", this.addresses);
        document.put("persisted", this.persisted);
        document.put("detail", this.detail);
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
                .closes(this.closes)
                .addresses(this.addresses)
                .persisted(this.persisted)
                .detail(this.detail);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "NarrowTaskAnswer[outcome, closes, addresses, persisted, detail]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String outcome;
        private @Nullable List<String> closes;
        private @Nullable Long addresses;
        private @Nullable Boolean persisted;
        private @Nullable String detail;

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
         * Sets closes.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder closes(final List<String> value) {
            this.closes = value;
            return this;
        }

        /**
         * Sets addresses.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder addresses(final long value) {
            this.addresses = value;
            return this;
        }

        /**
         * Sets persisted.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder persisted(final boolean value) {
            this.persisted = value;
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
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public NarrowTaskAnswer build() {
            return new NarrowTaskAnswer(
                    Objects.requireNonNull(this.outcome, "outcome"),
                    Objects.requireNonNull(this.closes, "closes"),
                    Objects.requireNonNull(this.addresses, "addresses"),
                    Objects.requireNonNull(this.persisted, "persisted"),
                    Objects.requireNonNull(this.detail, "detail"));
        }
    }
}
