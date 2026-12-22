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
 * The record StoryWorkReply.
 *
 * @param work The member work.
 * @param resavable The held saves of the run that `resaveWork` takes: each keeps a task's end the
 *     store refused before it wrote while the run is not halted; empty for none.
 */
public record StoryWorkReply(@Nullable PlanWork work, List<String> resavable)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<StoryWorkReply> SHAPE =
            Shapes.object(
                    members_ -> {
                        final PlanWork work = members_.nullable("work", PlanWork.SHAPE);
                        final List<String> resavable =
                                members_.required("resavable", Shapes.list(Shapes.TEXT));
                        if (!members_.sound() || resavable == null) {
                            return null;
                        }
                        return new StoryWorkReply(work, resavable);
                    });

    /** Refuses a missing member and copies the lists. */
    public StoryWorkReply {
        resavable = List.copyOf(resavable);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<StoryWorkReply> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("work", this.work == null ? null : this.work.toDocument());
        document.put("resavable", this.resavable);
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
        return new Builder().work(this.work).resavable(this.resavable);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "StoryWorkReply[work, resavable]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable PlanWork work;
        private @Nullable List<String> resavable;

        private Builder() {}

        /**
         * Sets work.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder work(final @Nullable PlanWork value) {
            this.work = value;
            return this;
        }

        /**
         * Sets resavable.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder resavable(final List<String> value) {
            this.resavable = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public StoryWorkReply build() {
            return new StoryWorkReply(
                    this.work, Objects.requireNonNull(this.resavable, "resavable"));
        }
    }
}
