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
 * The answer of SetEgress.
 *
 * @param outcome What became of a change to a project's egress. - `CHANGED`: No longer sent: Porelo
 *     changes no project file. A change without dryRun is refused with Failed. - `PREVIEWED`: What
 *     it would do, with dryRun set; entry is the egress section to write. - `NO_CHANGE`: The file
 *     already says that. - `NO_SUCH_SET`: A named set is not installed on this machine, so the file
 *     would name nothing real. Nothing was written; detail says which. - `REFUSED_BY_CLASS`: The
 *     project's security class forbids declaring egress at all - an offline project declares
 *     nothing. detail says so in the words the project reader uses. - `UNREADABLE`: The project
 *     file could not be read. detail says why. - `NOT_WRITTEN`: No longer sent: Porelo changes no
 *     project file.
 * @param opens Hosts the change adds, with the origin that grants each. In the order they were
 *     granted.
 * @param closes Hosts it takes away.
 * @param cost What reaching a forge costs a guarded project, when this change opens one and the
 *     project did not already reach one. "" otherwise - said once, when it becomes true.
 * @param detail Why it was refused. "" when nothing went wrong.
 * @param entry With PREVIEWED, the egress section as the project file must read for the change,
 *     YAML in the file's own form, which a person writes. Absent otherwise.
 */
public record SetEgressAnswer(
        String outcome,
        List<EgressHost> opens,
        List<EgressHost> closes,
        String cost,
        String detail,
        @Nullable String entry)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<SetEgressAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String outcome = members_.required("outcome", Shapes.TEXT);
                        final List<EgressHost> opens =
                                members_.required("opens", Shapes.list(EgressHost.SHAPE));
                        final List<EgressHost> closes =
                                members_.required("closes", Shapes.list(EgressHost.SHAPE));
                        final String cost = members_.required("cost", Shapes.TEXT);
                        final String detail = members_.required("detail", Shapes.TEXT);
                        final String entry = members_.optional("entry", Shapes.TEXT);
                        if (!members_.sound()
                                || outcome == null
                                || opens == null
                                || closes == null
                                || cost == null
                                || detail == null) {
                            return null;
                        }
                        return new SetEgressAnswer(outcome, opens, closes, cost, detail, entry);
                    });

    /** Refuses a missing member and copies the lists. */
    public SetEgressAnswer {
        Objects.requireNonNull(outcome, "outcome");
        opens = List.copyOf(opens);
        closes = List.copyOf(closes);
        Objects.requireNonNull(cost, "cost");
        Objects.requireNonNull(detail, "detail");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<SetEgressAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("outcome", this.outcome);
        document.put("opens", Shapes.each(this.opens, each1 -> each1.toDocument()));
        document.put("closes", Shapes.each(this.closes, each1 -> each1.toDocument()));
        document.put("cost", this.cost);
        document.put("detail", this.detail);
        if (this.entry != null) {
            document.put("entry", this.entry);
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
                .outcome(this.outcome)
                .opens(this.opens)
                .closes(this.closes)
                .cost(this.cost)
                .detail(this.detail)
                .entry(this.entry);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "SetEgressAnswer[outcome, opens, closes, cost, detail, entry]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String outcome;
        private @Nullable List<EgressHost> opens;
        private @Nullable List<EgressHost> closes;
        private @Nullable String cost;
        private @Nullable String detail;
        private @Nullable String entry;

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
         * Sets opens.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder opens(final List<EgressHost> value) {
            this.opens = value;
            return this;
        }

        /**
         * Sets closes.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder closes(final List<EgressHost> value) {
            this.closes = value;
            return this;
        }

        /**
         * Sets cost.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder cost(final String value) {
            this.cost = value;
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
         * Sets entry.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder entry(final @Nullable String value) {
            this.entry = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public SetEgressAnswer build() {
            return new SetEgressAnswer(
                    Objects.requireNonNull(this.outcome, "outcome"),
                    Objects.requireNonNull(this.opens, "opens"),
                    Objects.requireNonNull(this.closes, "closes"),
                    Objects.requireNonNull(this.cost, "cost"),
                    Objects.requireNonNull(this.detail, "detail"),
                    this.entry);
        }
    }
}
