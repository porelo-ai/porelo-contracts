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
 * One run of a workflow for a commit.
 *
 * @param name As the forge spells it, one line of printable text.
 * @param result What became of it, lower case, or its state while it is not finished: "queued" |
 *     "in_progress" | ...
 * @param event What started it, lower case as the forge spells it: "push", "pull_request", ...; at
 *     most 64 code points.
 * @param id The forge's run id, one printable line of at most 64 code points; absent when the
 *     reader names none.
 */
public record BuildRun(String name, String result, @Nullable String event, @Nullable String id)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<BuildRun> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String name = members_.required("name", Shapes.TEXT);
                        final String result = members_.required("result", Shapes.TEXT);
                        final String event = members_.optional("event", Shapes.TEXT);
                        final String id = members_.optional("id", Shapes.TEXT);
                        if (!members_.sound() || name == null || result == null) {
                            return null;
                        }
                        return new BuildRun(name, result, event, id);
                    });

    /** Refuses a missing member and copies the lists. */
    public BuildRun {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(result, "result");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<BuildRun> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("name", this.name);
        document.put("result", this.result);
        if (this.event != null) {
            document.put("event", this.event);
        }
        if (this.id != null) {
            document.put("id", this.id);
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
        return new Builder().name(this.name).result(this.result).event(this.event).id(this.id);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "BuildRun[name, result, event, id]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String name;
        private @Nullable String result;
        private @Nullable String event;
        private @Nullable String id;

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
         * Sets result.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder result(final String value) {
            this.result = value;
            return this;
        }

        /**
         * Sets event.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder event(final @Nullable String value) {
            this.event = value;
            return this;
        }

        /**
         * Sets id.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder id(final @Nullable String value) {
            this.id = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public BuildRun build() {
            return new BuildRun(
                    Objects.requireNonNull(this.name, "name"),
                    Objects.requireNonNull(this.result, "result"),
                    this.event,
                    this.id);
        }
    }
}
