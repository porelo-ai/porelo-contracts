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
 * One reason why the plan starts nothing now; CONVERSATION_UNREACHABLE, MEMORY_SHORT and
 * SIGN_IN_NEEDED keep only the starts they name, and the rest of the plan goes on. Porelo's hold
 * after a restart is one of STARTS_HELD, named in `holds` like every other.
 *
 * @param code STARTS_HELD: the account's unattended starts are held, `holds` names each, or none
 *     where Porelo did not say, which is never read as no hold. VAULT_LOCKED: the Porelo-Vault is
 *     locked; the placements rest on the last read (`placedAt`). USAGE_REACHED: the agents' usage
 *     limit is reached. NO_DEPUTY: the deputy is not live. RECORDS_UNREAD: Porelo's task records
 *     are not read yet. CONVERSATION_UNREACHABLE: a plan's chat cannot be reached now, in Porelo's
 *     words, which keeps that plan's tasks that start in its chat and passes by itself.
 *     FUNCTION_NOT_OFFERED: this machine's Porelo does not offer a function the plans' work needs,
 *     `text` names each; it passes by itself once they are offered. MEMORY_SHORT: too little of the
 *     person's memory on the host is free; `text` says in Porelo's words what the person may use,
 *     what is in use and what is free. It keeps only the starts Porelo refused for it, stops no
 *     other offer and passes by itself. SIGN_IN_NEEDED: Porelo refused a start because the agent
 *     `agent` names has no sign-in on this machine for the provider of its model; it keeps only
 *     that agent's starts, which start by themselves once the person signed it in. Each such agent
 *     is a reason of its own.
 * @param text The reason in words.
 * @param holds For STARTS_HELD, each hold of the account's starts, Porelo's after a restart
 *     included; empty otherwise.
 * @param agent Present exactly with SIGN_IN_NEEDED: the agent that needs the sign-in, by the name
 *     Porelo's Start names it.
 */
public record PlanHeldReason(
        String code, String text, List<StartsHold> holds, @Nullable String agent)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<PlanHeldReason> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String code = members_.required("code", Shapes.TEXT);
                        final String text = members_.required("text", Shapes.TEXT);
                        final List<StartsHold> holds =
                                members_.required("holds", Shapes.list(StartsHold.SHAPE));
                        final String agent = members_.optional("agent", Shapes.TEXT);
                        if (!members_.sound() || code == null || text == null || holds == null) {
                            return null;
                        }
                        return new PlanHeldReason(code, text, holds, agent);
                    });

    /** Refuses a missing member and copies the lists. */
    public PlanHeldReason {
        Objects.requireNonNull(code, "code");
        Objects.requireNonNull(text, "text");
        holds = List.copyOf(holds);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PlanHeldReason> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("code", this.code);
        document.put("text", this.text);
        document.put("holds", Shapes.each(this.holds, each1 -> each1.toDocument()));
        if (this.agent != null) {
            document.put("agent", this.agent);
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
        return new Builder().code(this.code).text(this.text).holds(this.holds).agent(this.agent);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PlanHeldReason[code, text, holds, agent]";
    }

    /** The words {@code code} has today; a reader passes over one it does not know. */
    public static final class CodeWords {
        /** STARTS_HELD. */
        public static final String STARTS_HELD = "STARTS_HELD";

        /** VAULT_LOCKED. */
        public static final String VAULT_LOCKED = "VAULT_LOCKED";

        /** USAGE_REACHED. */
        public static final String USAGE_REACHED = "USAGE_REACHED";

        /** NO_DEPUTY. */
        public static final String NO_DEPUTY = "NO_DEPUTY";

        /** RECORDS_UNREAD. */
        public static final String RECORDS_UNREAD = "RECORDS_UNREAD";

        /** CONVERSATION_UNREACHABLE. */
        public static final String CONVERSATION_UNREACHABLE = "CONVERSATION_UNREACHABLE";

        /** FUNCTION_NOT_OFFERED. */
        public static final String FUNCTION_NOT_OFFERED = "FUNCTION_NOT_OFFERED";

        /** MEMORY_SHORT. */
        public static final String MEMORY_SHORT = "MEMORY_SHORT";

        /** SIGN_IN_NEEDED. */
        public static final String SIGN_IN_NEEDED = "SIGN_IN_NEEDED";

        private CodeWords() {
            throw new UnsupportedOperationException("Utility class");
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String code;
        private @Nullable String text;
        private @Nullable List<StartsHold> holds;
        private @Nullable String agent;

        private Builder() {}

        /**
         * Sets code.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder code(final String value) {
            this.code = value;
            return this;
        }

        /**
         * Sets text.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder text(final String value) {
            this.text = value;
            return this;
        }

        /**
         * Sets holds.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder holds(final List<StartsHold> value) {
            this.holds = value;
            return this;
        }

        /**
         * Sets agent.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder agent(final @Nullable String value) {
            this.agent = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PlanHeldReason build() {
            return new PlanHeldReason(
                    Objects.requireNonNull(this.code, "code"),
                    Objects.requireNonNull(this.text, "text"),
                    Objects.requireNonNull(this.holds, "holds"),
                    this.agent);
        }
    }
}
