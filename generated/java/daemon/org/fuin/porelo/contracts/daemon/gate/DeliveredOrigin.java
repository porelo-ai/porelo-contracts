package org.fuin.porelo.contracts.daemon.gate;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * Where a pushed file came from, when Porelo delivered its content into the task.
 *
 * @param kind HAND_IN: a file handed into /porelo/files.
 * @param name The delivered file's name.
 * @param by Who delivered it: an account, or "porelo".
 * @param at When, UTC.
 * @param sha256 The delivered content's sha256, hex.
 * @param from The https address a fetched file came from, as the task's porelo-mcp said it, never
 *     checked. Absent for a file a person or Porelo handed in, never empty.
 */
public record DeliveredOrigin(
        String kind, String name, String by, String at, String sha256, @Nullable String from)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<DeliveredOrigin> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String kind = members_.required("kind", Shapes.TEXT);
                        final String name = members_.required("name", Shapes.TEXT);
                        final String by = members_.required("by", Shapes.TEXT);
                        final String at = members_.required("at", Shapes.TEXT);
                        final String sha256 = members_.required("sha256", Shapes.TEXT);
                        final String from = members_.optional("from", Shapes.TEXT);
                        if (!members_.sound()
                                || kind == null
                                || name == null
                                || by == null
                                || at == null
                                || sha256 == null) {
                            return null;
                        }
                        return new DeliveredOrigin(kind, name, by, at, sha256, from);
                    });

    /** Refuses a missing member and copies the lists. */
    public DeliveredOrigin {
        Objects.requireNonNull(kind, "kind");
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(by, "by");
        Objects.requireNonNull(at, "at");
        Objects.requireNonNull(sha256, "sha256");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<DeliveredOrigin> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("kind", this.kind);
        document.put("name", this.name);
        document.put("by", this.by);
        document.put("at", this.at);
        document.put("sha256", this.sha256);
        if (this.from != null) {
            document.put("from", this.from);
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
                .kind(this.kind)
                .name(this.name)
                .by(this.by)
                .at(this.at)
                .sha256(this.sha256)
                .from(this.from);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "DeliveredOrigin[kind, name, by, at, sha256, from]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String kind;
        private @Nullable String name;
        private @Nullable String by;
        private @Nullable String at;
        private @Nullable String sha256;
        private @Nullable String from;

        private Builder() {}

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
         * Sets by.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder by(final String value) {
            this.by = value;
            return this;
        }

        /**
         * Sets at.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder at(final String value) {
            this.at = value;
            return this;
        }

        /**
         * Sets sha256.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder sha256(final String value) {
            this.sha256 = value;
            return this;
        }

        /**
         * Sets from.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder from(final @Nullable String value) {
            this.from = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public DeliveredOrigin build() {
            return new DeliveredOrigin(
                    Objects.requireNonNull(this.kind, "kind"),
                    Objects.requireNonNull(this.name, "name"),
                    Objects.requireNonNull(this.by, "by"),
                    Objects.requireNonNull(this.at, "at"),
                    Objects.requireNonNull(this.sha256, "sha256"),
                    this.from);
        }
    }
}
