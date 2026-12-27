package org.fuin.porelo.contracts.daemon.taskcontrol;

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
 * The forge credential a start would need and this machine does not have.
 *
 * @param need What a task needs a forge credential for. One of `FETCH`, `PUSH`, `REVIEW`.
 * @param address The forge's address, without a credential.
 * @param command The one command to run ON THAT MACHINE, as arguments; never a secret among them.
 */
public record MissingForgeCredential(String need, String address, List<String> command)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<MissingForgeCredential> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String need = members_.required("need", Shapes.TEXT);
                        final String address = members_.required("address", Shapes.TEXT);
                        final List<String> command =
                                members_.required("command", Shapes.list(Shapes.TEXT));
                        if (!members_.sound()
                                || need == null
                                || address == null
                                || command == null) {
                            return null;
                        }
                        return new MissingForgeCredential(need, address, command);
                    });

    /** Refuses a missing member and copies the lists. */
    public MissingForgeCredential {
        Objects.requireNonNull(need, "need");
        Objects.requireNonNull(address, "address");
        command = List.copyOf(command);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<MissingForgeCredential> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("need", this.need);
        document.put("address", this.address);
        document.put("command", this.command);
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
        return new Builder().need(this.need).address(this.address).command(this.command);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "MissingForgeCredential[need, address, command]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String need;
        private @Nullable String address;
        private @Nullable List<String> command;

        private Builder() {}

        /**
         * Sets need.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder need(final String value) {
            this.need = value;
            return this;
        }

        /**
         * Sets address.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder address(final String value) {
            this.address = value;
            return this;
        }

        /**
         * Sets command.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder command(final List<String> value) {
            this.command = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public MissingForgeCredential build() {
            return new MissingForgeCredential(
                    Objects.requireNonNull(this.need, "need"),
                    Objects.requireNonNull(this.address, "address"),
                    Objects.requireNonNull(this.command, "command"));
        }
    }
}
