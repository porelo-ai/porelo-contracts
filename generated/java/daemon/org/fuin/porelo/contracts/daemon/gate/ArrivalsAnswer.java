package org.fuin.porelo.contracts.daemon.gate;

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
 * The answer of Arrivals.
 *
 * @param state read or cannot-say. An armed repository without commits still has an armed row.
 * @param why host-file-unavailable for a missing/unreadable/unsafe file, host-answer-refused for
 *     malformed data or names.
 * @param entries Ledger order. Each row has verdict (accepted, migrated or armed) and arrived
 *     (UTC). accepted adds commit, ref and signer (kind, fingerprint, principal, certificate,
 *     signed_by); migrated adds commit; armed marks installation of the hook. Empty on cannot-say.
 *     An empty file is unavailable, never a successful empty history.
 */
public record ArrivalsAnswer(String state, @Nullable String why, List<Arrival> entries)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<ArrivalsAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String state = members_.required("state", Shapes.TEXT);
                        final String why = members_.optional("why", Shapes.TEXT);
                        final List<Arrival> entries =
                                members_.required("entries", Shapes.list(Arrival.SHAPE));
                        if (!members_.sound() || state == null || entries == null) {
                            return null;
                        }
                        return new ArrivalsAnswer(state, why, entries);
                    });

    /** Refuses a missing member and copies the lists. */
    public ArrivalsAnswer {
        Objects.requireNonNull(state, "state");
        entries = List.copyOf(entries);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ArrivalsAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("state", this.state);
        if (this.why != null) {
            document.put("why", this.why);
        }
        document.put("entries", Shapes.each(this.entries, each1 -> each1.toDocument()));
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
        return new Builder().state(this.state).why(this.why).entries(this.entries);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ArrivalsAnswer[state, why, entries]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String state;
        private @Nullable String why;
        private @Nullable List<Arrival> entries;

        private Builder() {}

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
         * Sets why.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder why(final @Nullable String value) {
            this.why = value;
            return this;
        }

        /**
         * Sets entries.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder entries(final List<Arrival> value) {
            this.entries = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ArrivalsAnswer build() {
            return new ArrivalsAnswer(
                    Objects.requireNonNull(this.state, "state"),
                    this.why,
                    Objects.requireNonNull(this.entries, "entries"));
        }
    }
}
