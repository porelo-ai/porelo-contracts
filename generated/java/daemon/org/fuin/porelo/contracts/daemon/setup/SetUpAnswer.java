package org.fuin.porelo.contracts.daemon.setup;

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
 * What a run that sets a machine up changed, as --json prints it; with --show, what it would
 * change.
 *
 * @param v The version of a document's form: 1.
 * @param changed Whether anything was changed.
 * @param parts The names of what was changed, each once; empty where nothing was.
 */
public record SetUpAnswer(long v, boolean changed, List<String> parts) implements WireRecord {

    /** How it is read. */
    public static final Shape<SetUpAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Long v = members_.required("v", Shapes.WHOLE);
                        final Boolean changed = members_.required("changed", Shapes.TRUTH);
                        final List<String> parts =
                                members_.required("parts", Shapes.list(Shapes.TEXT));
                        if (!members_.sound() || v == null || changed == null || parts == null) {
                            return null;
                        }
                        return new SetUpAnswer(v, changed, parts);
                    });

    /** Refuses a missing member and copies the lists. */
    public SetUpAnswer {
        parts = List.copyOf(parts);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<SetUpAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("v", this.v);
        document.put("changed", this.changed);
        document.put("parts", this.parts);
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
        return new Builder().v(this.v).changed(this.changed).parts(this.parts);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "SetUpAnswer[v, changed, parts]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable Long v;
        private @Nullable Boolean changed;
        private @Nullable List<String> parts;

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
         * Sets changed.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder changed(final boolean value) {
            this.changed = value;
            return this;
        }

        /**
         * Sets parts.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder parts(final List<String> value) {
            this.parts = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public SetUpAnswer build() {
            return new SetUpAnswer(
                    Objects.requireNonNull(this.v, "v"),
                    Objects.requireNonNull(this.changed, "changed"),
                    Objects.requireNonNull(this.parts, "parts"));
        }
    }
}
