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
 * One time a plan's deputy ran.
 *
 * @param since The member since.
 * @param until Absent while it runs.
 */
public record PlanDeputyRun(String since, @Nullable String until) implements WireRecord {

    /** How it is read. */
    public static final Shape<PlanDeputyRun> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String since = members_.required("since", Shapes.TEXT);
                        final String until = members_.optional("until", Shapes.TEXT);
                        if (!members_.sound() || since == null) {
                            return null;
                        }
                        return new PlanDeputyRun(since, until);
                    });

    /** Refuses a missing member and copies the lists. */
    public PlanDeputyRun {
        Objects.requireNonNull(since, "since");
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
        return new Builder().since(this.since).until(this.until);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PlanDeputyRun[since, until]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String since;
        private @Nullable String until;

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
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PlanDeputyRun build() {
            return new PlanDeputyRun(Objects.requireNonNull(this.since, "since"), this.until);
        }
    }
}
