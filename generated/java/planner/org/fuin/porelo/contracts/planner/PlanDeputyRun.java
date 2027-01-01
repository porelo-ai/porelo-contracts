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
 * One time a plan's deputy ran.
 *
 * @param since The member since.
 * @param until Absent while it runs.
 * @param weaker Whether the task runs or ran with less protection than Porelo's own, as Porelo's
 *     record of it says. The planner keeps no rule of its own. Absent, it reads as true.
 * @param runtime The runtime the task's container runs or ran under, in the word of Porelo's
 *     record, one not known here too. Absent, it is not known.
 * @param lacks The protections the task does not have, in the words of Porelo's record, those not
 *     known here too. Empty, it lacks none; absent, nothing is known, which is never read as
 *     lacking none.
 */
public record PlanDeputyRun(
        String since,
        @Nullable String until,
        @Nullable Boolean weaker,
        @Nullable String runtime,
        @Nullable List<String> lacks)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<PlanDeputyRun> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String since = members_.required("since", Shapes.TEXT);
                        final String until = members_.optional("until", Shapes.TEXT);
                        final Boolean weaker = members_.optional("weaker", Shapes.TRUTH);
                        final String runtime = members_.optional("runtime", Shapes.TEXT);
                        final List<String> lacks =
                                members_.optional("lacks", Shapes.list(Shapes.TEXT));
                        if (!members_.sound() || since == null) {
                            return null;
                        }
                        return new PlanDeputyRun(since, until, weaker, runtime, lacks);
                    });

    /** Refuses a missing member and copies the lists. */
    public PlanDeputyRun {
        Objects.requireNonNull(since, "since");
        lacks = lacks == null ? null : List.copyOf(lacks);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PlanDeputyRun> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("since", this.since);
        if (this.until != null) {
            document.put("until", this.until);
        }
        if (this.weaker != null) {
            document.put("weaker", this.weaker);
        }
        if (this.runtime != null) {
            document.put("runtime", this.runtime);
        }
        if (this.lacks != null) {
            document.put("lacks", this.lacks);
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
                .since(this.since)
                .until(this.until)
                .weaker(this.weaker)
                .runtime(this.runtime)
                .lacks(this.lacks);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PlanDeputyRun[since, until, weaker, runtime, lacks]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String since;
        private @Nullable String until;
        private @Nullable Boolean weaker;
        private @Nullable String runtime;
        private @Nullable List<String> lacks;

        private Builder() {}

        /**
         * Sets since.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder since(final String value) {
            this.since = value;
            return this;
        }

        /**
         * Sets until.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder until(final @Nullable String value) {
            this.until = value;
            return this;
        }

        /**
         * Sets weaker.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder weaker(final @Nullable Boolean value) {
            this.weaker = value;
            return this;
        }

        /**
         * Sets runtime.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder runtime(final @Nullable String value) {
            this.runtime = value;
            return this;
        }

        /**
         * Sets lacks.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder lacks(final @Nullable List<String> value) {
            this.lacks = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PlanDeputyRun build() {
            return new PlanDeputyRun(
                    Objects.requireNonNull(this.since, "since"),
                    this.until,
                    this.weaker,
                    this.runtime,
                    this.lacks);
        }
    }
}
