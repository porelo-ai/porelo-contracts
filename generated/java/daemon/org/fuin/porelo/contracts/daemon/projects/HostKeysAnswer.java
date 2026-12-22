package org.fuin.porelo.contracts.daemon.projects;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.fuin.porelo.contracts.daemon.common.HostKey;
import org.jspecify.annotations.Nullable;

/**
 * The answer of HostKeys.
 *
 * @param host The member host.
 * @param known Whether this machine already remembers a key for it.
 * @param keys The member keys.
 */
public record HostKeysAnswer(String host, boolean known, List<HostKey> keys) implements WireRecord {

    /** How it is read. */
    public static final Shape<HostKeysAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String host = members_.required("host", Shapes.TEXT);
                        final Boolean known = members_.required("known", Shapes.TRUTH);
                        final List<HostKey> keys =
                                members_.required("keys", Shapes.list(HostKey.SHAPE));
                        if (!members_.sound() || host == null || known == null || keys == null) {
                            return null;
                        }
                        return new HostKeysAnswer(host, known, keys);
                    });

    /** Refuses a missing member and copies the lists. */
    public HostKeysAnswer {
        Objects.requireNonNull(host, "host");
        keys = List.copyOf(keys);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<HostKeysAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("host", this.host);
        document.put("known", this.known);
        document.put("keys", Shapes.each(this.keys, each1 -> each1.toDocument()));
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
        return new Builder().host(this.host).known(this.known).keys(this.keys);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "HostKeysAnswer[host, known, keys]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String host;
        private @Nullable Boolean known;
        private @Nullable List<HostKey> keys;

        private Builder() {}

        /**
         * Sets host.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder host(final String value) {
            this.host = value;
            return this;
        }

        /**
         * Sets known.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder known(final boolean value) {
            this.known = value;
            return this;
        }

        /**
         * Sets keys.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder keys(final List<HostKey> value) {
            this.keys = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public HostKeysAnswer build() {
            return new HostKeysAnswer(
                    Objects.requireNonNull(this.host, "host"),
                    Objects.requireNonNull(this.known, "known"),
                    Objects.requireNonNull(this.keys, "keys"));
        }
    }
}
