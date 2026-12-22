package org.fuin.porelo.contracts.adapter.directory;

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
 * The answer of Reach.
 *
 * @param reach The member reach.
 */
public record ReachAnswer(List<TokenReach> reach) implements WireRecord {

    /** How it is read. */
    public static final Shape<ReachAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<TokenReach> reach =
                                members_.required("reach", Shapes.list(TokenReach.SHAPE));
                        if (!members_.sound() || reach == null) {
                            return null;
                        }
                        return new ReachAnswer(reach);
                    });

    /** Refuses a missing member and copies the lists. */
    public ReachAnswer {
        reach = List.copyOf(reach);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ReachAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("reach", Shapes.each(this.reach, each1 -> each1.toDocument()));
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
        return new Builder().reach(this.reach);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ReachAnswer[reach]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<TokenReach> reach;

        private Builder() {}

        /**
         * Sets reach.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder reach(final List<TokenReach> value) {
            this.reach = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ReachAnswer build() {
            return new ReachAnswer(Objects.requireNonNull(this.reach, "reach"));
        }
    }
}
