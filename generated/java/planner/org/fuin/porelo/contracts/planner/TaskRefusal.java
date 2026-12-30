package org.fuin.porelo.contracts.planner;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.DraftReading;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * What a Start was refused with, kept as given; the planner judges no name of Porelo's. The
 * planner's own refusal of an offer it does not start is named NotStartedByPlanner, with the right
 * or the reason in `detail`.
 *
 * @param name Porelo's name for the refusal, 1 to 64 letters and digits.
 * @param parameters The refusal's parameters, each key 1 to 64 characters; no control character
 *     anywhere.
 * @param detail Porelo's words, with no control character but line breaks, and a longer text
 *     shortened in its middle. Empty where Porelo sent none; the planner puts no sentence of its
 *     own in their place. For NotStartedByPlanner alone the planner's words.
 */
public record TaskRefusal(String name, Map<String, String> parameters, String detail)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<TaskRefusal> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String name = members_.required("name", Shapes.TEXT);
                        final Map<String, String> parameters =
                                members_.required("parameters", Shapes.map(Shapes.TEXT));
                        final String detail = members_.required("detail", Shapes.TEXT);
                        if (!members_.sound()
                                || name == null
                                || parameters == null
                                || detail == null) {
                            return null;
                        }
                        return new TaskRefusal(name, parameters, detail);
                    });

    /** Refuses a missing member and copies the lists. */
    public TaskRefusal {
        Objects.requireNonNull(name, "name");
        parameters = Shapes.copy(parameters);
        Objects.requireNonNull(detail, "detail");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<TaskRefusal> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    /**
     * Reads what can be read of a document already parsed.
     *
     * @param document What Json parsed.
     * @return The draft and every fault, the same as {@link #read} gives.
     */
    public static DraftReading<Draft> readDraft(final @Nullable Object document) {
        return Shapes.readDraft(Draft.SHAPE, Draft.EMPTY, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("name", this.name);
        document.put("parameters", this.parameters);
        document.put("detail", this.detail);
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
        return new Builder().name(this.name).parameters(this.parameters).detail(this.detail);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "TaskRefusal[name, parameters, detail]";
    }

    /**
     * What could be read; a member is absent when it was missing or unreadable, and the faults say
     * which.
     *
     * @param name As {@link TaskRefusal#name}.
     * @param parameters As {@link TaskRefusal#parameters}.
     * @param detail As {@link TaskRefusal#detail}.
     */
    public record Draft(
            @Nullable String name,
            @Nullable Map<String, @Nullable String> parameters,
            @Nullable String detail) {

        /** How it is read. */
        public static final Shape<Draft> SHAPE =
                Shapes.object(
                        members_ ->
                                new Draft(
                                        members_.required("name", Shapes.TEXT),
                                        members_.required(
                                                "parameters", Shapes.draftMap(Shapes.TEXT)),
                                        members_.required("detail", Shapes.TEXT)));

        /** The draft with nothing in it. */
        public static final Draft EMPTY = new Draft(null, null, null);

        /** Names the members, never a value. */
        @Override
        public String toString() {
            return "TaskRefusal.Draft[name, parameters, detail]";
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String name;
        private @Nullable Map<String, String> parameters;
        private @Nullable String detail;

        private Builder() {}

        /**
         * Sets name.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder name(final String value) {
            this.name = value;
            return this;
        }

        /**
         * Sets parameters.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder parameters(final Map<String, String> value) {
            this.parameters = value;
            return this;
        }

        /**
         * Sets detail.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder detail(final String value) {
            this.detail = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public TaskRefusal build() {
            return new TaskRefusal(
                    Objects.requireNonNull(this.name, "name"),
                    Objects.requireNonNull(this.parameters, "parameters"),
                    Objects.requireNonNull(this.detail, "detail"));
        }
    }
}
