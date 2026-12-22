package org.fuin.porelo.contracts.daemon.taskcare;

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
 * The answer of LiftStartsHold.
 *
 * @param listed The member listed.
 */
public record LiftStartsHoldAnswer(List<String> listed) implements WireRecord {

    /** How it is read. */
    public static final Shape<LiftStartsHoldAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<String> listed =
                                members_.required("listed", Shapes.list(Shapes.TEXT));
                        if (!members_.sound() || listed == null) {
                            return null;
                        }
                        return new LiftStartsHoldAnswer(listed);
                    });

    /** Refuses a missing member and copies the lists. */
    public LiftStartsHoldAnswer {
        listed = List.copyOf(listed);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<LiftStartsHoldAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("listed", this.listed);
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
        return new Builder().listed(this.listed);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "LiftStartsHoldAnswer[listed]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<String> listed;

        private Builder() {}

        /**
         * Sets listed.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder listed(final List<String> value) {
            this.listed = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public LiftStartsHoldAnswer build() {
            return new LiftStartsHoldAnswer(Objects.requireNonNull(this.listed, "listed"));
        }
    }
}
