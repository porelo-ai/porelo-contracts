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
 * One item of a batch: SAVED when its change stands, UNCHANGED when it asked for what stood
 * already, REFUSED with the refusal as the call alone would have answered it.
 *
 * @param item The item's id; for a new issue, its id when it stands, otherwise null.
 * @param key A new issue's key, as sent.
 * @param outcome The member outcome.
 * @param state A moved issue's state after the batch.
 * @param version The item's known version after the batch, for a SAVED or UNCHANGED item the
 *     read-back holds as one item; absent for a REFUSED item or when its new version could not be
 *     read.
 * @param raised For an issue, the stories raised with it in the same save.
 * @param refusal A refusal of the board: what it names is an item, a save, a text or the tracker.
 */
public record ItemResult(
        @Nullable String item,
        @Nullable String key,
        String outcome,
        @Nullable String state,
        @Nullable String version,
        @Nullable List<String> raised,
        @Nullable TrackerProblem refusal)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<ItemResult> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String item = members_.nullable("item", Shapes.TEXT);
                        final String key = members_.optional("key", Shapes.TEXT);
                        final String outcome = members_.required("outcome", Shapes.TEXT);
                        final String state = members_.optional("state", Shapes.TEXT);
                        final String version = members_.optional("version", Shapes.TEXT);
                        final List<String> raised =
                                members_.optional("raised", Shapes.list(Shapes.TEXT));
                        final TrackerProblem refusal =
                                members_.optional("refusal", TrackerProblem.SHAPE);
                        if (!members_.sound() || outcome == null) {
                            return null;
                        }
                        return new ItemResult(item, key, outcome, state, version, raised, refusal);
                    });

    /** Refuses a missing member and copies the lists. */
    public ItemResult {
        Objects.requireNonNull(outcome, "outcome");
        raised = raised == null ? null : List.copyOf(raised);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ItemResult> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("item", this.item);
        if (this.key != null) {
            document.put("key", this.key);
        }
        document.put("outcome", this.outcome);
        if (this.state != null) {
            document.put("state", this.state);
        }
        if (this.version != null) {
            document.put("version", this.version);
        }
        if (this.raised != null) {
            document.put("raised", this.raised);
        }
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
        return new Builder()
                .item(this.item)
                .key(this.key)
                .outcome(this.outcome)
                .state(this.state)
                .version(this.version)
                .raised(this.raised)
                .refusal(this.refusal);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ItemResult[item, key, outcome, state, version, raised, refusal]";
    }

    /** The words {@code outcome} has today; a reader passes over one it does not know. */
    public static final class OutcomeWords {
        /** SAVED. */
        public static final String SAVED = "SAVED";

        /** UNCHANGED. */
        public static final String UNCHANGED = "UNCHANGED";

        /** REFUSED. */
        public static final String REFUSED = "REFUSED";

        private OutcomeWords() {
            throw new UnsupportedOperationException("Utility class");
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String item;
        private @Nullable String key;
        private @Nullable String outcome;
        private @Nullable String state;
        private @Nullable String version;
        private @Nullable List<String> raised;
        private @Nullable TrackerProblem refusal;

        private Builder() {}

        /**
         * Sets item.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder item(final @Nullable String value) {
            this.item = value;
            return this;
        }

        /**
         * Sets key.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder key(final @Nullable String value) {
            this.key = value;
            return this;
        }

        /**
         * Sets outcome.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder outcome(final String value) {
            this.outcome = value;
            return this;
        }

        /**
         * Sets state.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder state(final @Nullable String value) {
            this.state = value;
            return this;
        }

        /**
         * Sets version.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder version(final @Nullable String value) {
            this.version = value;
            return this;
        }

        /**
         * Sets raised.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder raised(final @Nullable List<String> value) {
            this.raised = value;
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
        public ItemResult build() {
            return new ItemResult(
                    this.item,
                    this.key,
                    Objects.requireNonNull(this.outcome, "outcome"),
                    this.state,
                    this.version,
                    this.raised,
                    this.refusal);
        }
    }
}
