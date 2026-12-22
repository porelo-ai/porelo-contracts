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
 * How one command of a try over several ended.
 *
 * @param command The command's id, as its save's `commands` names it.
 * @param target What the command writes, as a command's `target` names it.
 * @param ending How a save or a command of it ended, by one name everywhere. SAVED stands at the
 *     tracker. REFUSED was refused before it wrote anything. NOT_SENT was not sent: it waits for
 *     the commands before it, or for the tracker, and is sent by the planner, or with the save it
 *     waits in. UNKNOWN may have been written: the tracker did not say, and the planner reads the
 *     board again to tell, so it is never told as not saved. NEEDLESS wrote nothing, since the
 *     board shows it already or a later change replaced it. HELD waits for a person to decide. A
 *     reader treats a name it does not know as none.
 */
public record HeldOutcome(String command, String target, String ending) implements WireRecord {

    /** How it is read. */
    public static final Shape<HeldOutcome> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String command = members_.required("command", Shapes.TEXT);
                        final String target = members_.required("target", Shapes.TEXT);
                        final String ending = members_.required("ending", Shapes.TEXT);
                        if (!members_.sound()
                                || command == null
                                || target == null
                                || ending == null) {
                            return null;
                        }
                        return new HeldOutcome(command, target, ending);
                    });

    /** Refuses a missing member and copies the lists. */
    public HeldOutcome {
        Objects.requireNonNull(command, "command");
        Objects.requireNonNull(target, "target");
        Objects.requireNonNull(ending, "ending");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<HeldOutcome> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("command", this.command);
        document.put("target", this.target);
        document.put("ending", this.ending);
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
        return new Builder().command(this.command).target(this.target).ending(this.ending);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "HeldOutcome[command, target, ending]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String command;
        private @Nullable String target;
        private @Nullable String ending;

        private Builder() {}

        /**
         * Sets command.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder command(final String value) {
            this.command = value;
            return this;
        }

        /**
         * Sets target.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder target(final String value) {
            this.target = value;
            return this;
        }

        /**
         * Sets ending.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder ending(final String value) {
            this.ending = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public HeldOutcome build() {
            return new HeldOutcome(
                    Objects.requireNonNull(this.command, "command"),
                    Objects.requireNonNull(this.target, "target"),
                    Objects.requireNonNull(this.ending, "ending"));
        }
    }
}
