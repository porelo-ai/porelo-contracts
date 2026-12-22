package org.fuin.porelo.contracts.daemon.messaging;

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
 * The answer of Peers.
 *
 * @param peers The member peers.
 */
public record PeersAnswer(List<TalkPeer> peers) implements WireRecord {

    /** How it is read. */
    public static final Shape<PeersAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<TalkPeer> peers =
                                members_.required("peers", Shapes.list(TalkPeer.SHAPE));
                        if (!members_.sound() || peers == null) {
                            return null;
                        }
                        return new PeersAnswer(peers);
                    });

    /** Refuses a missing member and copies the lists. */
    public PeersAnswer {
        peers = List.copyOf(peers);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PeersAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("peers", Shapes.each(this.peers, each1 -> each1.toDocument()));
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
        return new Builder().peers(this.peers);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PeersAnswer[peers]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<TalkPeer> peers;

        private Builder() {}

        /**
         * Sets peers.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder peers(final List<TalkPeer> value) {
            this.peers = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PeersAnswer build() {
            return new PeersAnswer(Objects.requireNonNull(this.peers, "peers"));
        }
    }
}
