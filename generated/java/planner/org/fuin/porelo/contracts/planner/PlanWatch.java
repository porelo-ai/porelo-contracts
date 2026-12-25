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
 * What the plan's watch sees now.
 *
 * @param at When it was computed.
 * @param tasks The plan's tasks at work, its deputy and its assistant left out.
 * @param findings The member findings.
 */
public record PlanWatch(String at, List<WatchedTask> tasks, List<WatchFinding> findings)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<PlanWatch> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String at = members_.required("at", Shapes.TEXT);
                        final List<WatchedTask> tasks =
                                members_.required("tasks", Shapes.list(WatchedTask.SHAPE));
                        final List<WatchFinding> findings =
                                members_.required("findings", Shapes.list(WatchFinding.SHAPE));
                        if (!members_.sound() || at == null || tasks == null || findings == null) {
                            return null;
                        }
                        return new PlanWatch(at, tasks, findings);
                    });

    /** Refuses a missing member and copies the lists. */
    public PlanWatch {
        Objects.requireNonNull(at, "at");
        tasks = List.copyOf(tasks);
        findings = List.copyOf(findings);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PlanWatch> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("at", this.at);
        document.put("tasks", Shapes.each(this.tasks, each1 -> each1.toDocument()));
        document.put("findings", Shapes.each(this.findings, each1 -> each1.toDocument()));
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
        return new Builder().at(this.at).tasks(this.tasks).findings(this.findings);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PlanWatch[at, tasks, findings]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String at;
        private @Nullable List<WatchedTask> tasks;
        private @Nullable List<WatchFinding> findings;

        private Builder() {}

        /**
         * Sets at.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder at(final String value) {
            this.at = value;
            return this;
        }

        /**
         * Sets tasks.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder tasks(final List<WatchedTask> value) {
            this.tasks = value;
            return this;
        }

        /**
         * Sets findings.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder findings(final List<WatchFinding> value) {
            this.findings = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PlanWatch build() {
            return new PlanWatch(
                    Objects.requireNonNull(this.at, "at"),
                    Objects.requireNonNull(this.tasks, "tasks"),
                    Objects.requireNonNull(this.findings, "findings"));
        }
    }
}
