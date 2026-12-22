package org.fuin.porelo.contracts.daemon.clearance;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The answer of Subscribe.
 *
 * @param key Names the question, for Verdict: pass it back unchanged. Absent on a connection that
 *     is no question, since it is settled already or never asked about.
 * @param destination Host or address the task asked for.
 * @param address The address an allow opens, for Verdict. Absent on a connection reported by the
 *     reader.
 * @param protocol tcp or udp.
 * @param port The port, 0 when there is none.
 * @param name The name the resolver answered the address for, "" when it answered none. On a
 *     question the watcher read itself alone.
 * @param shown What a person is shown: the name with the address, or the address, each with its
 *     port. Absent on a connection reported by the reader.
 * @param project The task's project. Absent on a connection reported by the reader.
 * @param at When it was blocked, ISO-8601; with a verdict, when it was decided. Absent on a
 *     connection reported by the reader.
 * @param prefix Where in the ruleset it was stopped. On a question the watcher read itself alone.
 * @param deadline When the watcher gives up, ISO-8601: "" when it never will, and with a verdict,
 *     as nothing waits any more. It belongs to the question, not to the packet. Absent on a
 *     connection reported by the reader.
 * @param verdict What was decided; absent while the question is open.
 * @param source Where the decision came from; absent while the question is open.
 * @param missed How many events were dropped since the last one on this stream, because it was read
 *     more slowly than they arrived. Absent when none were.
 */
public record SubscribeAnswer(
        @Nullable String key,
        String destination,
        @Nullable String address,
        String protocol,
        long port,
        @Nullable String name,
        @Nullable String shown,
        @Nullable String project,
        @Nullable String at,
        @Nullable String prefix,
        @Nullable String deadline,
        @Nullable String verdict,
        @Nullable String source,
        @Nullable Long missed)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<SubscribeAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String key = members_.optional("key", Shapes.TEXT);
                        final String destination = members_.required("destination", Shapes.TEXT);
                        final String address = members_.optional("address", Shapes.TEXT);
                        final String protocol = members_.required("protocol", Shapes.TEXT);
                        final Long port = members_.required("port", Shapes.WHOLE);
                        final String name = members_.optional("name", Shapes.TEXT);
                        final String shown = members_.optional("shown", Shapes.TEXT);
                        final String project = members_.optional("project", Shapes.TEXT);
                        final String at = members_.optional("at", Shapes.TEXT);
                        final String prefix = members_.optional("prefix", Shapes.TEXT);
                        final String deadline = members_.optional("deadline", Shapes.TEXT);
                        final String verdict = members_.optional("verdict", Shapes.TEXT);
                        final String source = members_.optional("source", Shapes.TEXT);
                        final Long missed = members_.optional("missed", Shapes.WHOLE);
                        if (!members_.sound()
                                || destination == null
                                || protocol == null
                                || port == null) {
                            return null;
                        }
                        return new SubscribeAnswer(
                                key,
                                destination,
                                address,
                                protocol,
                                port,
                                name,
                                shown,
                                project,
                                at,
                                prefix,
                                deadline,
                                verdict,
                                source,
                                missed);
                    });

    /** Refuses a missing member and copies the lists. */
    public SubscribeAnswer {
        Objects.requireNonNull(destination, "destination");
        Objects.requireNonNull(protocol, "protocol");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<SubscribeAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        if (this.key != null) {
            document.put("key", this.key);
        }
        document.put("destination", this.destination);
        if (this.address != null) {
            document.put("address", this.address);
        }
        document.put("protocol", this.protocol);
        document.put("port", this.port);
        if (this.name != null) {
            document.put("name", this.name);
        }
        if (this.shown != null) {
            document.put("shown", this.shown);
        }
        if (this.project != null) {
            document.put("project", this.project);
        }
        if (this.at != null) {
            document.put("at", this.at);
        }
        if (this.prefix != null) {
            document.put("prefix", this.prefix);
        }
        if (this.deadline != null) {
            document.put("deadline", this.deadline);
        }
        if (this.verdict != null) {
            document.put("verdict", this.verdict);
        }
        if (this.source != null) {
            document.put("source", this.source);
        }
        if (this.missed != null) {
            document.put("missed", this.missed);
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
                .key(this.key)
                .destination(this.destination)
                .address(this.address)
                .protocol(this.protocol)
                .port(this.port)
                .name(this.name)
                .shown(this.shown)
                .project(this.project)
                .at(this.at)
                .prefix(this.prefix)
                .deadline(this.deadline)
                .verdict(this.verdict)
                .source(this.source)
                .missed(this.missed);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "SubscribeAnswer[key, destination, address, protocol, port, name, shown, project,"
                   + " at, prefix, deadline, verdict, source, missed]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String key;
        private @Nullable String destination;
        private @Nullable String address;
        private @Nullable String protocol;
        private @Nullable Long port;
        private @Nullable String name;
        private @Nullable String shown;
        private @Nullable String project;
        private @Nullable String at;
        private @Nullable String prefix;
        private @Nullable String deadline;
        private @Nullable String verdict;
        private @Nullable String source;
        private @Nullable Long missed;

        private Builder() {}

        /**
         * Sets key.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder key(final @Nullable String value) {
            this.key = value;
            return this;
        }

        /**
         * Sets destination.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder destination(final String value) {
            this.destination = value;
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
         * Sets protocol.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder protocol(final String value) {
            this.protocol = value;
            return this;
        }

        /**
         * Sets port.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder port(final long value) {
            this.port = value;
            return this;
        }

        /**
         * Sets name.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder name(final @Nullable String value) {
            this.name = value;
            return this;
        }

        /**
         * Sets shown.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder shown(final @Nullable String value) {
            this.shown = value;
            return this;
        }

        /**
         * Sets project.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder project(final @Nullable String value) {
            this.project = value;
            return this;
        }

        /**
         * Sets at.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder at(final @Nullable String value) {
            this.at = value;
            return this;
        }

        /**
         * Sets prefix.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder prefix(final @Nullable String value) {
            this.prefix = value;
            return this;
        }

        /**
         * Sets deadline.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder deadline(final @Nullable String value) {
            this.deadline = value;
            return this;
        }

        /**
         * Sets verdict.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder verdict(final @Nullable String value) {
            this.verdict = value;
            return this;
        }

        /**
         * Sets source.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder source(final @Nullable String value) {
            this.source = value;
            return this;
        }

        /**
         * Sets missed.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder missed(final @Nullable Long value) {
            this.missed = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public SubscribeAnswer build() {
            return new SubscribeAnswer(
                    this.key,
                    Objects.requireNonNull(this.destination, "destination"),
                    this.address,
                    Objects.requireNonNull(this.protocol, "protocol"),
                    Objects.requireNonNull(this.port, "port"),
                    this.name,
                    this.shown,
                    this.project,
                    this.at,
                    this.prefix,
                    this.deadline,
                    this.verdict,
                    this.source,
                    this.missed);
        }
    }
}
