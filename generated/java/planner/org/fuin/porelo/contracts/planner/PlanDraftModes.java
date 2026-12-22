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
 * The work modes of one story, or one issue of no story, of a draft, as its order would be judged
 * on the board as last read.
 *
 * @param run The story's id, or the issue's id for an issue of no story.
 * @param offered The modes its work rule names, in the rule's order.
 * @param chosen The mode its release orders it in: the person's choice, else the mode a plan takes
 *     by default, the unattended mode where the rule offers it, else the rule's first.
 * @param picked Whether `chosen` is the person's choice; else it is the plan's default, which
 *     follows the work rules and which a window does not send back. A choice the rule no longer
 *     offers stays named, and the release is refused as InvalidSettings (400) until another is
 *     chosen.
 */
public record PlanDraftModes(String run, List<String> offered, String chosen, boolean picked)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<PlanDraftModes> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String run = members_.required("run", Shapes.TEXT);
                        final List<String> offered =
                                members_.required("offered", Shapes.list(Shapes.TEXT));
                        final String chosen = members_.required("chosen", Shapes.TEXT);
                        final Boolean picked = members_.required("picked", Shapes.TRUTH);
                        if (!members_.sound()
                                || run == null
                                || offered == null
                                || chosen == null
                                || picked == null) {
                            return null;
                        }
                        return new PlanDraftModes(run, offered, chosen, picked);
                    });

    /** Refuses a missing member and copies the lists. */
    public PlanDraftModes {
        Objects.requireNonNull(run, "run");
        offered = List.copyOf(offered);
        Objects.requireNonNull(chosen, "chosen");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PlanDraftModes> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("run", this.run);
        document.put("offered", this.offered);
        document.put("chosen", this.chosen);
        document.put("picked", this.picked);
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
                .run(this.run)
                .offered(this.offered)
                .chosen(this.chosen)
                .picked(this.picked);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PlanDraftModes[run, offered, chosen, picked]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String run;
        private @Nullable List<String> offered;
        private @Nullable String chosen;
        private @Nullable Boolean picked;

        private Builder() {}

        /**
         * Sets run.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder run(final String value) {
            this.run = value;
            return this;
        }

        /**
         * Sets offered.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder offered(final List<String> value) {
            this.offered = value;
            return this;
        }

        /**
         * Sets chosen.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder chosen(final String value) {
            this.chosen = value;
            return this;
        }

        /**
         * Sets picked.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder picked(final boolean value) {
            this.picked = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PlanDraftModes build() {
            return new PlanDraftModes(
                    Objects.requireNonNull(this.run, "run"),
                    Objects.requireNonNull(this.offered, "offered"),
                    Objects.requireNonNull(this.chosen, "chosen"),
                    Objects.requireNonNull(this.picked, "picked"));
        }
    }
}
