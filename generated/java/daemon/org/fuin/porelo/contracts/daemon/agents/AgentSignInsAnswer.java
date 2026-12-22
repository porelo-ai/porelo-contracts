package org.fuin.porelo.contracts.daemon.agents;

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
 * The answer of AgentSignIns.
 *
 * @param signIns The member signIns.
 */
public record AgentSignInsAnswer(List<AgentSignIn> signIns) implements WireRecord {

    /** How it is read. */
    public static final Shape<AgentSignInsAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<AgentSignIn> signIns =
                                members_.required("signIns", Shapes.list(AgentSignIn.SHAPE));
                        if (!members_.sound() || signIns == null) {
                            return null;
                        }
                        return new AgentSignInsAnswer(signIns);
                    });

    /** Refuses a missing member and copies the lists. */
    public AgentSignInsAnswer {
        signIns = List.copyOf(signIns);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<AgentSignInsAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("signIns", Shapes.each(this.signIns, each1 -> each1.toDocument()));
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
        return new Builder().signIns(this.signIns);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "AgentSignInsAnswer[signIns]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<AgentSignIn> signIns;

        private Builder() {}

        /**
         * Sets signIns.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder signIns(final List<AgentSignIn> value) {
            this.signIns = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public AgentSignInsAnswer build() {
            return new AgentSignInsAnswer(Objects.requireNonNull(this.signIns, "signIns"));
        }
    }
}
