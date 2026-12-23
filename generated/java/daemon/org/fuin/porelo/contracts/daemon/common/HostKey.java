package org.fuin.porelo.contracts.daemon.common;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * One key a host offers, as this machine saw it.
 *
 * @param type The algorithm, as ssh names it.
 * @param fingerprint SHA256:... - the form ssh itself prints, and the form a person is told out of
 *     band.
 * @param published Whether the forge at this very host publishes this key, asked over checked https
 *     through its adapter: true where it is among the keys the forge publishes, false where the
 *     forge publishes others, which may be another machine answering in its place. Absent where the
 *     adapter was not or could not be asked over https, the forge publishes none, or what it
 *     publishes is not for this port: nothing is known, and it is never read as true. True says
 *     that host and key belong together, never that the host is the one the person means. It trusts
 *     nothing by itself: trusting the key stays the person's act.
 */
public record HostKey(String type, String fingerprint, @Nullable Boolean published)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<HostKey> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String type = members_.required("type", Shapes.TEXT);
                        final String fingerprint = members_.required("fingerprint", Shapes.TEXT);
                        final Boolean published = members_.optional("published", Shapes.TRUTH);
                        if (!members_.sound() || type == null || fingerprint == null) {
                            return null;
                        }
                        return new HostKey(type, fingerprint, published);
                    });

    /** Refuses a missing member and copies the lists. */
    public HostKey {
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(fingerprint, "fingerprint");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<HostKey> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("type", this.type);
        document.put("fingerprint", this.fingerprint);
        if (this.published != null) {
            document.put("published", this.published);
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
                .type(this.type)
                .fingerprint(this.fingerprint)
                .published(this.published);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "HostKey[type, fingerprint, published]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String type;
        private @Nullable String fingerprint;
        private @Nullable Boolean published;

        private Builder() {}

        /**
         * Sets type.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder type(final String value) {
            this.type = value;
            return this;
        }

        /**
         * Sets fingerprint.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder fingerprint(final String value) {
            this.fingerprint = value;
            return this;
        }

        /**
         * Sets published.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder published(final @Nullable Boolean value) {
            this.published = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public HostKey build() {
            return new HostKey(
                    Objects.requireNonNull(this.type, "type"),
                    Objects.requireNonNull(this.fingerprint, "fingerprint"),
                    this.published);
        }
    }
}
