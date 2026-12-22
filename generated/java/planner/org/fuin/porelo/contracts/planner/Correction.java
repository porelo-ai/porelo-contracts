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
 * The one change that sets a warning right, which the person picks and confirms on the board.
 *
 * @param kind An open name of the change; a window offers a kind it does not know as none. Known
 *     kinds are Move - the issue moved into the state picked, previewed and saved through
 *     /moves/preview and /moves as any move of it -, Priority - the story's priority set to the one
 *     picked, previewed and saved through /corrections/preview and /corrections - and Labels - a
 *     repository's labels brought to the topic labels, previewed and saved through
 *     /corrections/preview and /corrections.
 * @param choices What the person picks from, each a name a request sends back as its `choice`; a
 *     state whose name is none such is not offered. At least one for every kind but a Labels, which
 *     offers none and has it empty. For a Move, the states in the workflow's order: its open states
 *     that no work alone enters, so a correction neither closes the item nor starts work on it.
 *     They are what the window offers: a Move is judged as any move by /moves, which may move the
 *     issue into any state of the workflow, a closed one too. For a Priority, the priorities the
 *     store can hold, the highest first, each one of Highest, High, Medium, Low and Lowest.
 */
public record Correction(String kind, List<String> choices) implements WireRecord {

    /** How it is read. */
    public static final Shape<Correction> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String kind = members_.required("kind", Shapes.TEXT);
                        final List<String> choices =
                                members_.required("choices", Shapes.list(Shapes.TEXT));
                        if (!members_.sound() || kind == null || choices == null) {
                            return null;
                        }
                        return new Correction(kind, choices);
                    });

    /** Refuses a missing member and copies the lists. */
    public Correction {
        Objects.requireNonNull(kind, "kind");
        choices = List.copyOf(choices);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<Correction> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("kind", this.kind);
        document.put("choices", this.choices);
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
        return new Builder().kind(this.kind).choices(this.choices);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "Correction[kind, choices]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String kind;
        private @Nullable List<String> choices;

        private Builder() {}

        /**
         * Sets kind.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder kind(final String value) {
            this.kind = value;
            return this;
        }

        /**
         * Sets choices.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder choices(final List<String> value) {
            this.choices = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public Correction build() {
            return new Correction(
                    Objects.requireNonNull(this.kind, "kind"),
                    Objects.requireNonNull(this.choices, "choices"));
        }
    }
}
