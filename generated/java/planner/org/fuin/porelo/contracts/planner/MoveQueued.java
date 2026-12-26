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
 * One issue of an agent's batch: QUEUED when its move is queued, UNCHANGED when it stood there
 * already, REFUSED with the refusal the rules gave when the batch was taken.
 *
 * @param id An issue's identifier, as the project's tracker or its local store names it, such as
 *     `web#502` or `NOMBA-123456`: a letter or digit first, then letters, digits, `.`, `_`, `#` and
 *     `-`, without `..`, at most 128 characters. Only the store knows its form, so a reader
 *     compares it as a whole and takes nothing out of it; the order is its `sortKey`, the short
 *     form to show its `shortName`.
 * @param state The member state.
 * @param refusal Why the move is refused; present exactly when REFUSED.
 */
public record MoveQueued(String id, String state, @Nullable TrackerProblem refusal)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<MoveQueued> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String id = members_.required("id", Shapes.TEXT);
                        final String state = members_.required("state", Shapes.TEXT);
                        final TrackerProblem refusal =
                                members_.optional("refusal", TrackerProblem.SHAPE);
                        if (!members_.sound() || id == null || state == null) {
                            return null;
                        }
                        return new MoveQueued(id, state, refusal);
                    });

    /** Refuses a missing member and copies the lists. */
    public MoveQueued {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(state, "state");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<MoveQueued> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("id", this.id);
        document.put("state", this.state);
        if (this.refusal != null) {
            document.put("refusal", this.refusal.toDocument());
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
        return new Builder().id(this.id).state(this.state).refusal(this.refusal);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "MoveQueued[id, state, refusal]";
    }

    /** The words {@code state} has today; a reader passes over one it does not know. */
    public static final class StateWords {
        /** QUEUED. */
        public static final String QUEUED = "QUEUED";

        /** UNCHANGED. */
        public static final String UNCHANGED = "UNCHANGED";

        /** REFUSED. */
        public static final String REFUSED = "REFUSED";

        private StateWords() {
            throw new UnsupportedOperationException("Utility class");
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String id;
        private @Nullable String state;
        private @Nullable TrackerProblem refusal;

        private Builder() {}

        /**
         * Sets id.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder id(final String value) {
            this.id = value;
            return this;
        }

        /**
         * Sets state.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder state(final String value) {
            this.state = value;
            return this;
        }

        /**
         * Sets refusal.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder refusal(final @Nullable TrackerProblem value) {
            this.refusal = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public MoveQueued build() {
            return new MoveQueued(
                    Objects.requireNonNull(this.id, "id"),
                    Objects.requireNonNull(this.state, "state"),
                    this.refusal);
        }
    }
}
