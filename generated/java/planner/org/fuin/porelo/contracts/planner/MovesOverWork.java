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
 * What works on the items of a batch of moves.
 *
 * @param runs Each run with a task at work over the batch, once; empty when none works there.
 */
public record MovesOverWork(List<RunAtWork> runs) implements WireRecord {

    /** How it is read. */
    public static final Shape<MovesOverWork> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<RunAtWork> runs =
                                members_.required("runs", Shapes.list(RunAtWork.SHAPE));
                        if (!members_.sound() || runs == null) {
                            return null;
                        }
                        return new MovesOverWork(runs);
                    });

    /** Refuses a missing member and copies the lists. */
    public MovesOverWork {
        runs = List.copyOf(runs);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<MovesOverWork> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("runs", Shapes.each(this.runs, each1 -> each1.toDocument()));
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
        return new Builder().runs(this.runs);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "MovesOverWork[runs]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<RunAtWork> runs;

        private Builder() {}

        /**
         * Sets runs.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder runs(final List<RunAtWork> value) {
            this.runs = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public MovesOverWork build() {
            return new MovesOverWork(Objects.requireNonNull(this.runs, "runs"));
        }
    }
}
