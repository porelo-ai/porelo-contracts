package org.fuin.porelo.contracts.daemon.messaging;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The answer of JoinMessages.
 *
 * @param transport The member transport.
 * @param login The member login.
 * @param shown The member shown.
 */
public record JoinMessagesAnswer(String transport, Map<String, String> login, String shown)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<JoinMessagesAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String transport = members_.required("transport", Shapes.TEXT);
                        final Map<String, String> login =
                                members_.required("login", Shapes.map(Shapes.TEXT));
                        final String shown = members_.required("shown", Shapes.TEXT);
                        if (!members_.sound()
                                || transport == null
                                || login == null
                                || shown == null) {
                            return null;
                        }
                        return new JoinMessagesAnswer(transport, login, shown);
                    });

    /** Refuses a missing member and copies the lists. */
    public JoinMessagesAnswer {
        Objects.requireNonNull(transport, "transport");
        login = Shapes.copy(login);
        Objects.requireNonNull(shown, "shown");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<JoinMessagesAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("transport", this.transport);
        document.put("login", this.login);
        document.put("shown", this.shown);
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
        return new Builder().transport(this.transport).login(this.login).shown(this.shown);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "JoinMessagesAnswer[transport, login, shown]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String transport;
        private @Nullable Map<String, String> login;
        private @Nullable String shown;

        private Builder() {}

        /**
         * Sets transport.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder transport(final String value) {
            this.transport = value;
            return this;
        }

        /**
         * Sets login.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder login(final Map<String, String> value) {
            this.login = value;
            return this;
        }

        /**
         * Sets shown.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder shown(final String value) {
            this.shown = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public JoinMessagesAnswer build() {
            return new JoinMessagesAnswer(
                    Objects.requireNonNull(this.transport, "transport"),
                    Objects.requireNonNull(this.login, "login"),
                    Objects.requireNonNull(this.shown, "shown"));
        }
    }
}
