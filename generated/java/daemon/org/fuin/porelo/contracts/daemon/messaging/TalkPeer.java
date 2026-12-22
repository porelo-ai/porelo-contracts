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
 * A peer a task may address, and what a person decided about it.
 *
 * @param name What a message addresses.
 * @param address '&lt;transport&gt;:&lt;rest&gt;'.
 * @param trust 'vouched' or 'external'. It decides whether what arrives is checked again here.
 * @param perDay How many messages a day this task may exchange with it, each way.
 * @param sentToday How many went out to it in the last day, as the budget counts them: a rolling
 *     day, so nothing is released by midnight arriving. The next one out is refused at perDay.
 * @param receivedToday How many from it reached the agent in the last day, counted the same way.
 * @param mode 'prompt', 'allow', 'deny' or 'off' - clearance's four, with the same meanings. Set
 *     once in the project's project.yml: 'mail.rules' for the project's own tasks, its conversation
 *     and everyone else, or the peer's own 'mode'.
 * @param held Whether a person holds everything for this peer, whatever the mode says. For the
 *     project: every task of it, including tasks started later, sees the same.
 */
public record TalkPeer(
        String name,
        String address,
        String trust,
        long perDay,
        long sentToday,
        long receivedToday,
        String mode,
        boolean held)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<TalkPeer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String name = members_.required("name", Shapes.TEXT);
                        final String address = members_.required("address", Shapes.TEXT);
                        final String trust = members_.required("trust", Shapes.TEXT);
                        final Long perDay = members_.required("perDay", Shapes.WHOLE);
                        final Long sentToday = members_.required("sentToday", Shapes.WHOLE);
                        final Long receivedToday = members_.required("receivedToday", Shapes.WHOLE);
                        final String mode = members_.required("mode", Shapes.TEXT);
                        final Boolean held = members_.required("held", Shapes.TRUTH);
                        if (!members_.sound()
                                || name == null
                                || address == null
                                || trust == null
                                || perDay == null
                                || sentToday == null
                                || receivedToday == null
                                || mode == null
                                || held == null) {
                            return null;
                        }
                        return new TalkPeer(
                                name, address, trust, perDay, sentToday, receivedToday, mode, held);
                    });

    /** Refuses a missing member and copies the lists. */
    public TalkPeer {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(address, "address");
        Objects.requireNonNull(trust, "trust");
        Objects.requireNonNull(mode, "mode");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<TalkPeer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("name", this.name);
        document.put("address", this.address);
        document.put("trust", this.trust);
        document.put("perDay", this.perDay);
        document.put("sentToday", this.sentToday);
        document.put("receivedToday", this.receivedToday);
        document.put("mode", this.mode);
        document.put("held", this.held);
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
                .name(this.name)
                .address(this.address)
                .trust(this.trust)
                .perDay(this.perDay)
                .sentToday(this.sentToday)
                .receivedToday(this.receivedToday)
                .mode(this.mode)
                .held(this.held);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "TalkPeer[name, address, trust, perDay, sentToday, receivedToday, mode, held]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String name;
        private @Nullable String address;
        private @Nullable String trust;
        private @Nullable Long perDay;
        private @Nullable Long sentToday;
        private @Nullable Long receivedToday;
        private @Nullable String mode;
        private @Nullable Boolean held;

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
         * Sets trust.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder trust(final String value) {
            this.trust = value;
            return this;
        }

        /**
         * Sets perDay.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder perDay(final long value) {
            this.perDay = value;
            return this;
        }

        /**
         * Sets sentToday.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder sentToday(final long value) {
            this.sentToday = value;
            return this;
        }

        /**
         * Sets receivedToday.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder receivedToday(final long value) {
            this.receivedToday = value;
            return this;
        }

        /**
         * Sets mode.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder mode(final String value) {
            this.mode = value;
            return this;
        }

        /**
         * Sets held.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder held(final boolean value) {
            this.held = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public TalkPeer build() {
            return new TalkPeer(
                    Objects.requireNonNull(this.name, "name"),
                    Objects.requireNonNull(this.address, "address"),
                    Objects.requireNonNull(this.trust, "trust"),
                    Objects.requireNonNull(this.perDay, "perDay"),
                    Objects.requireNonNull(this.sentToday, "sentToday"),
                    Objects.requireNonNull(this.receivedToday, "receivedToday"),
                    Objects.requireNonNull(this.mode, "mode"),
                    Objects.requireNonNull(this.held, "held"));
        }
    }
}
