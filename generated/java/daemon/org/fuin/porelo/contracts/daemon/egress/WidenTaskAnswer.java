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
 * The answer of WidenTask.
 *
 * @param outcome What became of widening a running task. - `WIDENED`: Applied to the running task.
 *     With RUN_AND_PROJECT, detail names the project file and holds the egress section a person
 *     writes into it; persisted is always false. - `NARROWED`: NarrowTask: taken back from the
 *     running task. - `PREVIEWED`: What it would do, having changed nothing. - `NO_CHANGE`: Every
 *     name was already granted to this run. - `NOT_RUNNING`: No such task, or it is not up. Nothing
 *     can be changed in a container that is gone. - `REFUSED_BY_CLASS`: The project is offline, so
 *     its tasks reach nothing and this is not a way around that. - `REFUSED_NAME`: A name asked for
 *     is refused for this task - by its agent, its project or its repository - and a widening does
 *     not take a refusal back. Nothing was changed; detail names it and who refused. -
 *     `NO_PROJECT_FILE`: The run WAS changed, and no section for the project file can be said:
 *     nothing knows where it is, or the change would not read there. Not a failure: the task can
 *     now reach the host, and detail says why. - `FAILED`: The run could not be widened at all.
 *     detail says why.
 * @param opens The names it grants, in the order they were asked for.
 * @param persisted Always false: Porelo changes no project file. With RUN_AND_PROJECT, detail holds
 *     what to write.
 * @param detail Why it was refused; with RUN_AND_PROJECT, the project file and the egress section a
 *     person writes into it. "" when there is nothing to say.
 */
public record WidenTaskAnswer(String outcome, List<String> opens, boolean persisted, String detail)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<WidenTaskAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String outcome = members_.required("outcome", Shapes.TEXT);
                        final List<String> opens =
                                members_.required("opens", Shapes.list(Shapes.TEXT));
                        final Boolean persisted = members_.required("persisted", Shapes.TRUTH);
                        final String detail = members_.required("detail", Shapes.TEXT);
                        if (!members_.sound()
                                || outcome == null
                                || opens == null
                                || persisted == null
                                || detail == null) {
                            return null;
                        }
                        return new WidenTaskAnswer(outcome, opens, persisted, detail);
                    });

    /** Refuses a missing member and copies the lists. */
    public WidenTaskAnswer {
        Objects.requireNonNull(outcome, "outcome");
        opens = List.copyOf(opens);
        Objects.requireNonNull(detail, "detail");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<WidenTaskAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("outcome", this.outcome);
        document.put("opens", this.opens);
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
                .opens(this.opens)
                .persisted(this.persisted)
                .detail(this.detail);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "WidenTaskAnswer[outcome, opens, persisted, detail]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String outcome;
        private @Nullable List<String> opens;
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
         * Sets opens.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder opens(final List<String> value) {
            this.opens = value;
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
        public WidenTaskAnswer build() {
            return new WidenTaskAnswer(
                    Objects.requireNonNull(this.outcome, "outcome"),
                    Objects.requireNonNull(this.opens, "opens"),
                    Objects.requireNonNull(this.persisted, "persisted"),
                    Objects.requireNonNull(this.detail, "detail"));
        }
    }
}
