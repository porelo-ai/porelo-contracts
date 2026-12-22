package org.fuin.porelo.contracts.messaging.transport;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.fuin.porelo.contracts.messaging.common.Service;
import org.jspecify.annotations.Nullable;

/**
 * What `describe` prints. poll, confirms and lifecycle agree with the functions the service names:
 * poll requires the function poll, a confirms of "receipt" the function receipt, one of "read" both
 * receipt and read, and every lifecycle verb is a function. A description that says otherwise is
 * refused.
 *
 * @param adapter The program's name, which is the name of its directory.
 * @param services One service, `transport`, of the contract `Transport`; it names at least one
 *     credential kind.
 * @param waitsOn One line of at most 80 characters naming what `setup` waits on, for example "the
 *     room's homeserver", shown before the transport is run.
 * @param poll Whether `poll` is worth calling at all; absent, it is not polled.
 * @param confirms How far the transport can confirm a message: "handover", "receipt" or "read".
 * @param max_bytes The most bytes of a message it carries.
 * @param shown Whether `send` takes `--shown`, the file with the line a person is shown for a
 *     message.
 * @param persons Whether `poll` takes `--persons` and hands over what people say in the
 *     conversation as well.
 * @param waits Whether `poll` takes `--wait`, so that the server may hold its answer open until
 *     something arrives.
 * @param mention Whether `send` takes `--mention`, the account of the task or person the message is
 *     for.
 * @param display Whether `enroll` takes `--display`, the nickname a task is shown under.
 * @param conversations Whether the transport keeps the conversations of one project apart, each
 *     named by `--conversation`. Absent or false, a start that names a conversation is refused
 *     before anything is made.
 * @param secrets "input" when the transport takes its secrets on its standard input; only then is
 *     it ever lent a person's credential. Otherwise it gets them as environment variables.
 * @param credentials The credentials it is given and those it borrows.
 * @param hosts The hosts it claims.
 * @param attests The facts it proves about a message from something the host cannot see afterwards,
 *     such as "owner"; empty for a transport that only carries bytes. A message handed over without
 *     a claimed fact is held; evidence of a fact nobody claims is ignored.
 * @param lifecycle The lifecycle verbs it offers; a verb it does not list is never run.
 * @param takes The options it takes beyond those every transport does: "login", "persons".
 * @param sockets The sockets it serves on, at most 16.
 * @param keeps How the transport is kept: the arguments that run each command, 1 to 16 of them,
 *     with the literal `&lt;dir&gt;` for the directory. Porelo runs neither.
 */
public record DescribeAnswer(
        String adapter,
        List<Service> services,
        @Nullable String waitsOn,
        @Nullable Boolean poll,
        @Nullable String confirms,
        @Nullable Long max_bytes,
        @Nullable Boolean shown,
        @Nullable Boolean persons,
        @Nullable Boolean waits,
        @Nullable Boolean mention,
        @Nullable Boolean display,
        @Nullable Boolean conversations,
        @Nullable String secrets,
        @Nullable List<Credential> credentials,
        @Nullable List<String> hosts,
        @Nullable List<String> attests,
        @Nullable List<String> lifecycle,
        @Nullable List<String> takes,
        @Nullable List<Socket> sockets,
        @Nullable Keeps keeps)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<DescribeAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String adapter = members_.required("adapter", Shapes.TEXT);
                        final List<Service> services =
                                members_.required("services", Shapes.list(Service.SHAPE));
                        final String waitsOn = members_.optional("waitsOn", Shapes.TEXT);
                        final Boolean poll = members_.optional("poll", Shapes.TRUTH);
                        final String confirms = members_.optional("confirms", Shapes.TEXT);
                        final Long max_bytes = members_.optional("max_bytes", Shapes.WHOLE);
                        final Boolean shown = members_.optional("shown", Shapes.TRUTH);
                        final Boolean persons = members_.optional("persons", Shapes.TRUTH);
                        final Boolean waits = members_.optional("waits", Shapes.TRUTH);
                        final Boolean mention = members_.optional("mention", Shapes.TRUTH);
                        final Boolean display = members_.optional("display", Shapes.TRUTH);
                        final Boolean conversations =
                                members_.optional("conversations", Shapes.TRUTH);
                        final String secrets = members_.optional("secrets", Shapes.TEXT);
                        final List<Credential> credentials =
                                members_.optional("credentials", Shapes.list(Credential.SHAPE));
                        final List<String> hosts =
                                members_.optional("hosts", Shapes.list(Shapes.TEXT));
                        final List<String> attests =
                                members_.optional("attests", Shapes.list(Shapes.TEXT));
                        final List<String> lifecycle =
                                members_.optional("lifecycle", Shapes.list(Shapes.TEXT));
                        final List<String> takes =
                                members_.optional("takes", Shapes.list(Shapes.TEXT));
                        final List<Socket> sockets =
                                members_.optional("sockets", Shapes.list(Socket.SHAPE));
                        final Keeps keeps = members_.optional("keeps", Keeps.SHAPE);
                        if (!members_.sound() || adapter == null || services == null) {
                            return null;
                        }
                        return new DescribeAnswer(
                                adapter,
                                services,
                                waitsOn,
                                poll,
                                confirms,
                                max_bytes,
                                shown,
                                persons,
                                waits,
                                mention,
                                display,
                                conversations,
                                secrets,
                                credentials,
                                hosts,
                                attests,
                                lifecycle,
                                takes,
                                sockets,
                                keeps);
                    });

    /** Refuses a missing member and copies the lists. */
    public DescribeAnswer {
        Objects.requireNonNull(adapter, "adapter");
        services = List.copyOf(services);
        credentials = credentials == null ? null : List.copyOf(credentials);
        hosts = hosts == null ? null : List.copyOf(hosts);
        attests = attests == null ? null : List.copyOf(attests);
        lifecycle = lifecycle == null ? null : List.copyOf(lifecycle);
        takes = takes == null ? null : List.copyOf(takes);
        sockets = sockets == null ? null : List.copyOf(sockets);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<DescribeAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("adapter", this.adapter);
        document.put("services", Shapes.each(this.services, each1 -> each1.toDocument()));
        if (this.waitsOn != null) {
            document.put("waitsOn", this.waitsOn);
        }
        if (this.poll != null) {
            document.put("poll", this.poll);
        }
        if (this.confirms != null) {
            document.put("confirms", this.confirms);
        }
        if (this.max_bytes != null) {
            document.put("max_bytes", this.max_bytes);
        }
        if (this.shown != null) {
            document.put("shown", this.shown);
        }
        if (this.persons != null) {
            document.put("persons", this.persons);
        }
        if (this.waits != null) {
            document.put("waits", this.waits);
        }
        if (this.mention != null) {
            document.put("mention", this.mention);
        }
        if (this.display != null) {
            document.put("display", this.display);
        }
        if (this.conversations != null) {
            document.put("conversations", this.conversations);
        }
        if (this.secrets != null) {
            document.put("secrets", this.secrets);
        }
        if (this.credentials != null) {
            document.put("credentials", Shapes.each(this.credentials, each1 -> each1.toDocument()));
        }
        if (this.hosts != null) {
            document.put("hosts", this.hosts);
        }
        if (this.attests != null) {
            document.put("attests", this.attests);
        }
        if (this.lifecycle != null) {
            document.put("lifecycle", this.lifecycle);
        }
        if (this.takes != null) {
            document.put("takes", this.takes);
        }
        if (this.sockets != null) {
            document.put("sockets", Shapes.each(this.sockets, each1 -> each1.toDocument()));
        }
        if (this.keeps != null) {
            document.put("keeps", this.keeps.toDocument());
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
                .adapter(this.adapter)
                .services(this.services)
                .waitsOn(this.waitsOn)
                .poll(this.poll)
                .confirms(this.confirms)
                .max_bytes(this.max_bytes)
                .shown(this.shown)
                .persons(this.persons)
                .waits(this.waits)
                .mention(this.mention)
                .display(this.display)
                .conversations(this.conversations)
                .secrets(this.secrets)
                .credentials(this.credentials)
                .hosts(this.hosts)
                .attests(this.attests)
                .lifecycle(this.lifecycle)
                .takes(this.takes)
                .sockets(this.sockets)
                .keeps(this.keeps);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "DescribeAnswer[adapter, services, waitsOn, poll, confirms, max_bytes, shown,"
                   + " persons, waits, mention, display, conversations, secrets, credentials,"
                   + " hosts, attests, lifecycle, takes, sockets, keeps]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String adapter;
        private @Nullable List<Service> services;
        private @Nullable String waitsOn;
        private @Nullable Boolean poll;
        private @Nullable String confirms;
        private @Nullable Long max_bytes;
        private @Nullable Boolean shown;
        private @Nullable Boolean persons;
        private @Nullable Boolean waits;
        private @Nullable Boolean mention;
        private @Nullable Boolean display;
        private @Nullable Boolean conversations;
        private @Nullable String secrets;
        private @Nullable List<Credential> credentials;
        private @Nullable List<String> hosts;
        private @Nullable List<String> attests;
        private @Nullable List<String> lifecycle;
        private @Nullable List<String> takes;
        private @Nullable List<Socket> sockets;
        private @Nullable Keeps keeps;

        private Builder() {}

        /**
         * Sets adapter.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder adapter(final String value) {
            this.adapter = value;
            return this;
        }

        /**
         * Sets services.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder services(final List<Service> value) {
            this.services = value;
            return this;
        }

        /**
         * Sets waitsOn.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder waitsOn(final @Nullable String value) {
            this.waitsOn = value;
            return this;
        }

        /**
         * Sets poll.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder poll(final @Nullable Boolean value) {
            this.poll = value;
            return this;
        }

        /**
         * Sets confirms.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder confirms(final @Nullable String value) {
            this.confirms = value;
            return this;
        }

        /**
         * Sets max_bytes.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder max_bytes(final @Nullable Long value) {
            this.max_bytes = value;
            return this;
        }

        /**
         * Sets shown.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder shown(final @Nullable Boolean value) {
            this.shown = value;
            return this;
        }

        /**
         * Sets persons.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder persons(final @Nullable Boolean value) {
            this.persons = value;
            return this;
        }

        /**
         * Sets waits.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder waits(final @Nullable Boolean value) {
            this.waits = value;
            return this;
        }

        /**
         * Sets mention.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder mention(final @Nullable Boolean value) {
            this.mention = value;
            return this;
        }

        /**
         * Sets display.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder display(final @Nullable Boolean value) {
            this.display = value;
            return this;
        }

        /**
         * Sets conversations.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder conversations(final @Nullable Boolean value) {
            this.conversations = value;
            return this;
        }

        /**
         * Sets secrets.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder secrets(final @Nullable String value) {
            this.secrets = value;
            return this;
        }

        /**
         * Sets credentials.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder credentials(final @Nullable List<Credential> value) {
            this.credentials = value;
            return this;
        }

        /**
         * Sets hosts.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder hosts(final @Nullable List<String> value) {
            this.hosts = value;
            return this;
        }

        /**
         * Sets attests.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder attests(final @Nullable List<String> value) {
            this.attests = value;
            return this;
        }

        /**
         * Sets lifecycle.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder lifecycle(final @Nullable List<String> value) {
            this.lifecycle = value;
            return this;
        }

        /**
         * Sets takes.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder takes(final @Nullable List<String> value) {
            this.takes = value;
            return this;
        }

        /**
         * Sets sockets.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder sockets(final @Nullable List<Socket> value) {
            this.sockets = value;
            return this;
        }

        /**
         * Sets keeps.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder keeps(final @Nullable Keeps value) {
            this.keeps = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public DescribeAnswer build() {
            return new DescribeAnswer(
                    Objects.requireNonNull(this.adapter, "adapter"),
                    Objects.requireNonNull(this.services, "services"),
                    this.waitsOn,
                    this.poll,
                    this.confirms,
                    this.max_bytes,
                    this.shown,
                    this.persons,
                    this.waits,
                    this.mention,
                    this.display,
                    this.conversations,
                    this.secrets,
                    this.credentials,
                    this.hosts,
                    this.attests,
                    this.lifecycle,
                    this.takes,
                    this.sockets,
                    this.keeps);
        }
    }
}
