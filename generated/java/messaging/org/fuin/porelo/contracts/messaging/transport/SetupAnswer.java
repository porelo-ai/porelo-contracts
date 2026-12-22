package org.fuin.porelo.contracts.messaging.transport;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * What `setup` prints.
 *
 * @param admitted Whether this machine is in the conversation. False means a person still has to
 *     let its account in, and no task starts until it is true; absent means true.
 * @param account The account's secrets, kept for the lifecycle verbs.
 * @param secrets The conversation's secrets, which `poll` reads and Porelo's own answers are sent
 *     with.
 * @param conversation What a peer's address stands for, handed to `send` as `--to`.
 * @param reaches Every host the project's messages reach, in the transport's own word: a name or an
 *     address, its port optional, or the absolute path of a Unix socket.
 * @param login The person's login this account goes by there.
 * @param address This machine's account there, as the server names it.
 * @param room The conversation as a person names it.
 * @param refused Why this machine is not admitted, as a person reads it, where the cause lasts.
 */
public record SetupAnswer(
        @Nullable Boolean admitted,
        @Nullable Map<String, String> account,
        @Nullable Map<String, String> secrets,
        @Nullable String conversation,
        @Nullable List<String> reaches,
        @Nullable String login,
        @Nullable String address,
        @Nullable String room,
        @Nullable String refused)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<SetupAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Boolean admitted = members_.optional("admitted", Shapes.TRUTH);
                        final Map<String, String> account =
                                members_.optional("account", Shapes.map(Shapes.TEXT));
                        final Map<String, String> secrets =
                                members_.optional("secrets", Shapes.map(Shapes.TEXT));
                        final String conversation = members_.optional("conversation", Shapes.TEXT);
                        final List<String> reaches =
                                members_.optional("reaches", Shapes.list(Shapes.TEXT));
                        final String login = members_.optional("login", Shapes.TEXT);
                        final String address = members_.optional("address", Shapes.TEXT);
                        final String room = members_.optional("room", Shapes.TEXT);
                        final String refused = members_.optional("refused", Shapes.TEXT);
                        if (!members_.sound()) {
                            return null;
                        }
                        return new SetupAnswer(
                                admitted,
                                account,
                                secrets,
                                conversation,
                                reaches,
                                login,
                                address,
                                room,
                                refused);
                    });

    /** Refuses a missing member and copies the lists. */
    public SetupAnswer {
        account = account == null ? null : Shapes.copy(account);
        secrets = secrets == null ? null : Shapes.copy(secrets);
        reaches = reaches == null ? null : List.copyOf(reaches);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<SetupAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        if (this.admitted != null) {
            document.put("admitted", this.admitted);
        }
        if (this.account != null) {
            document.put("account", this.account);
        }
        if (this.secrets != null) {
            document.put("secrets", this.secrets);
        }
        if (this.conversation != null) {
            document.put("conversation", this.conversation);
        }
        if (this.reaches != null) {
            document.put("reaches", this.reaches);
        }
        if (this.login != null) {
            document.put("login", this.login);
        }
        if (this.address != null) {
            document.put("address", this.address);
        }
        if (this.room != null) {
            document.put("room", this.room);
        }
        if (this.refused != null) {
            document.put("refused", this.refused);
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
                .admitted(this.admitted)
                .account(this.account)
                .secrets(this.secrets)
                .conversation(this.conversation)
                .reaches(this.reaches)
                .login(this.login)
                .address(this.address)
                .room(this.room)
                .refused(this.refused);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "SetupAnswer[admitted, account, secrets, conversation, reaches, login, address,"
                   + " room, refused]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable Boolean admitted;
        private @Nullable Map<String, String> account;
        private @Nullable Map<String, String> secrets;
        private @Nullable String conversation;
        private @Nullable List<String> reaches;
        private @Nullable String login;
        private @Nullable String address;
        private @Nullable String room;
        private @Nullable String refused;

        private Builder() {}

        /**
         * Sets admitted.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder admitted(final @Nullable Boolean value) {
            this.admitted = value;
            return this;
        }

        /**
         * Sets account.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder account(final @Nullable Map<String, String> value) {
            this.account = value;
            return this;
        }

        /**
         * Sets secrets.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder secrets(final @Nullable Map<String, String> value) {
            this.secrets = value;
            return this;
        }

        /**
         * Sets conversation.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder conversation(final @Nullable String value) {
            this.conversation = value;
            return this;
        }

        /**
         * Sets reaches.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder reaches(final @Nullable List<String> value) {
            this.reaches = value;
            return this;
        }

        /**
         * Sets login.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder login(final @Nullable String value) {
            this.login = value;
            return this;
        }

        /**
         * Sets address.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder address(final @Nullable String value) {
            this.address = value;
            return this;
        }

        /**
         * Sets room.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder room(final @Nullable String value) {
            this.room = value;
            return this;
        }

        /**
         * Sets refused.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder refused(final @Nullable String value) {
            this.refused = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public SetupAnswer build() {
            return new SetupAnswer(
                    this.admitted,
                    this.account,
                    this.secrets,
                    this.conversation,
                    this.reaches,
                    this.login,
                    this.address,
                    this.room,
                    this.refused);
        }
    }
}
