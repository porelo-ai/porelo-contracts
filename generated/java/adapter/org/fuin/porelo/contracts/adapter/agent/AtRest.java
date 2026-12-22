package org.fuin.porelo.contracts.adapter.agent;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * What an agent's screen shows when it has finished a turn and waits for the next, at its prompt.
 * At least one of the two lists holds something.
 *
 * @param shows What must all be on the screen.
 * @param lacks What must none be on it.
 */
public record AtRest(@Nullable List<String> shows, @Nullable List<String> lacks)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<AtRest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<String> shows =
                                members_.optional("shows", Shapes.list(Shapes.TEXT));
                        final List<String> lacks =
                                members_.optional("lacks", Shapes.list(Shapes.TEXT));
                        if (!members_.sound()) {
                            return null;
                        }
                        return new AtRest(shows, lacks);
                    });

    /** Refuses a missing member and copies the lists. */
    public AtRest {
        shows = shows == null ? null : List.copyOf(shows);
        lacks = lacks == null ? null : List.copyOf(lacks);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<AtRest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        if (this.shows != null) {
            document.put("shows", this.shows);
        }
        if (this.lacks != null) {
            document.put("lacks", this.lacks);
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
        return new Builder().shows(this.shows).lacks(this.lacks);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "AtRest[shows, lacks]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<String> shows;
        private @Nullable List<String> lacks;

        private Builder() {}

        /**
         * Sets shows.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder shows(final @Nullable List<String> value) {
            this.shows = value;
            return this;
        }

        /**
         * Sets lacks.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder lacks(final @Nullable List<String> value) {
            this.lacks = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public AtRest build() {
            return new AtRest(this.shows, this.lacks);
        }
    }
}
