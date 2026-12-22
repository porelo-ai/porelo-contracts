package org.fuin.porelo.contracts.daemon.projects;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * One ecosystem adapter's answer to ProposeProject.
 *
 * @param name Its name, as Ecosystems lists it.
 * @param state recognized; refused (it could not be started or asked); or its own refusal as its
 *     contract names it, NotRecognized or Unreadable.
 * @param why Why, for any state but recognized; else "".
 */
public record ProposalAdapter(String name, String state, String why) implements WireRecord {

    /** How it is read. */
    public static final Shape<ProposalAdapter> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String name = members_.required("name", Shapes.TEXT);
                        final String state = members_.required("state", Shapes.TEXT);
                        final String why = members_.required("why", Shapes.TEXT);
                        if (!members_.sound() || name == null || state == null || why == null) {
                            return null;
                        }
                        return new ProposalAdapter(name, state, why);
                    });

    /** Refuses a missing member and copies the lists. */
    public ProposalAdapter {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(state, "state");
        Objects.requireNonNull(why, "why");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ProposalAdapter> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("name", this.name);
        document.put("state", this.state);
        document.put("why", this.why);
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
        return new Builder().name(this.name).state(this.state).why(this.why);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ProposalAdapter[name, state, why]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String name;
        private @Nullable String state;
        private @Nullable String why;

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
         * @param value The value.
         * @return This builder.
         */
        public Builder why(final String value) {
            this.why = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ProposalAdapter build() {
            return new ProposalAdapter(
                    Objects.requireNonNull(this.name, "name"),
                    Objects.requireNonNull(this.state, "state"),
                    Objects.requireNonNull(this.why, "why"));
        }
    }
}
