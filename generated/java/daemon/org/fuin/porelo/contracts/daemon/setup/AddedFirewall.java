package org.fuin.porelo.contracts.daemon.setup;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * A line of the record: the firewall that was closed.
 *
 * @param v The version of a document's form: 1.
 * @param by Who wrote a line of the record, and undoes what it names.
 * @param kind The member kind.
 * @param path The absolute path of the writer's own rule file.
 * @param unit The writer's own unit that loads it.
 */
public record AddedFirewall(long v, Writer by, String kind, String path, String unit)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<AddedFirewall> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Long v = members_.required("v", Shapes.WHOLE);
                        final Writer by = members_.required("by", Shapes.word(Writer::of));
                        final String kind = members_.required("kind", Shapes.TEXT);
                        final String path = members_.required("path", Shapes.TEXT);
                        final String unit = members_.required("unit", Shapes.TEXT);
                        if (!members_.sound()
                                || v == null
                                || by == null
                                || kind == null
                                || path == null
                                || unit == null) {
                            return null;
                        }
                        return new AddedFirewall(v, by, kind, path, unit);
                    });

    /** Refuses a missing member and copies the lists. */
    public AddedFirewall {
        Objects.requireNonNull(by, "by");
        Objects.requireNonNull(kind, "kind");
        Objects.requireNonNull(path, "path");
        Objects.requireNonNull(unit, "unit");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<AddedFirewall> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("v", this.v);
        document.put("by", this.by.text());
        document.put("kind", this.kind);
        document.put("path", this.path);
        document.put("unit", this.unit);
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
        return new Builder().v(this.v).by(this.by).kind(this.kind).path(this.path).unit(this.unit);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "AddedFirewall[v, by, kind, path, unit]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable Long v;
        private @Nullable Writer by;
        private @Nullable String kind;
        private @Nullable String path;
        private @Nullable String unit;

        private Builder() {}

        /**
         * Sets v.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder v(final long value) {
            this.v = value;
            return this;
        }

        /**
         * Sets by.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder by(final Writer value) {
            this.by = value;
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
         * Sets path.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder path(final String value) {
            this.path = value;
            return this;
        }

        /**
         * Sets unit.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder unit(final String value) {
            this.unit = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public AddedFirewall build() {
            return new AddedFirewall(
                    Objects.requireNonNull(this.v, "v"),
                    Objects.requireNonNull(this.by, "by"),
                    Objects.requireNonNull(this.kind, "kind"),
                    Objects.requireNonNull(this.path, "path"),
                    Objects.requireNonNull(this.unit, "unit"));
        }
    }
}
