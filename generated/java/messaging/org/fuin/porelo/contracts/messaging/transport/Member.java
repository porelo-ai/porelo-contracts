package org.fuin.porelo.contracts.messaging.transport;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * One member of a conversation. No text of it holds a control character.
 *
 * @param id The member's account, at most 1024 characters, each once.
 * @param shown The name shown, at most 256 characters.
 * @param state "join" or "invite".
 * @param kind "task", "person", "helper" or "other".
 * @param task For a task alone, and always then: the name `enroll` was given, at most 64
 *     characters, each once.
 * @param login For a task of a transport that takes "login", and always then: the login it belongs
 *     to.
 */
public record Member(
        String id,
        String shown,
        String state,
        String kind,
        @Nullable String task,
        @Nullable String login)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<Member> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String id = members_.required("id", Shapes.TEXT);
                        final String shown = members_.required("shown", Shapes.TEXT);
                        final String state = members_.required("state", Shapes.TEXT);
                        final String kind = members_.required("kind", Shapes.TEXT);
                        final String task = members_.optional("task", Shapes.TEXT);
                        final String login = members_.optional("login", Shapes.TEXT);
                        if (!members_.sound()
                                || id == null
                                || shown == null
                                || state == null
                                || kind == null) {
                            return null;
                        }
                        return new Member(id, shown, state, kind, task, login);
                    });

    /** Refuses a missing member and copies the lists. */
    public Member {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(shown, "shown");
        Objects.requireNonNull(state, "state");
        Objects.requireNonNull(kind, "kind");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<Member> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("id", this.id);
        document.put("shown", this.shown);
        document.put("state", this.state);
        document.put("kind", this.kind);
        if (this.task != null) {
            document.put("task", this.task);
        }
        if (this.login != null) {
            document.put("login", this.login);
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
                .id(this.id)
                .shown(this.shown)
                .state(this.state)
                .kind(this.kind)
                .task(this.task)
                .login(this.login);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "Member[id, shown, state, kind, task, login]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String id;
        private @Nullable String shown;
        private @Nullable String state;
        private @Nullable String kind;
        private @Nullable String task;
        private @Nullable String login;

        private Builder() {}

        /**
         * Sets id.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder id(final String value) {
            this.id = value;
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
         * Sets task.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder task(final @Nullable String value) {
            this.task = value;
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
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public Member build() {
            return new Member(
                    Objects.requireNonNull(this.id, "id"),
                    Objects.requireNonNull(this.shown, "shown"),
                    Objects.requireNonNull(this.state, "state"),
                    Objects.requireNonNull(this.kind, "kind"),
                    this.task,
                    this.login);
        }
    }
}
