package org.fuin.porelo.contracts.daemon.taskcare;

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
 * One task a panic stopped, or would have stopped.
 *
 * @param name Container name, which is what Start takes to bring it back.
 * @param helpers How many helper processes it had.
 * @param surviving Helpers, and the container, that outlived the stop and have to be stopped by
 *     hand. Empty is the normal case.
 */
public record PanickedTask(String name, long helpers, List<String> surviving)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<PanickedTask> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String name = members_.required("name", Shapes.TEXT);
                        final Long helpers = members_.required("helpers", Shapes.WHOLE);
                        final List<String> surviving =
                                members_.required("surviving", Shapes.list(Shapes.TEXT));
                        if (!members_.sound()
                                || name == null
                                || helpers == null
                                || surviving == null) {
                            return null;
                        }
                        return new PanickedTask(name, helpers, surviving);
                    });

    /** Refuses a missing member and copies the lists. */
    public PanickedTask {
        Objects.requireNonNull(name, "name");
        surviving = List.copyOf(surviving);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PanickedTask> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("name", this.name);
        document.put("helpers", this.helpers);
        document.put("surviving", this.surviving);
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
        return new Builder().name(this.name).helpers(this.helpers).surviving(this.surviving);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PanickedTask[name, helpers, surviving]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String name;
        private @Nullable Long helpers;
        private @Nullable List<String> surviving;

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
         * Sets helpers.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder helpers(final long value) {
            this.helpers = value;
            return this;
        }

        /**
         * Sets surviving.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder surviving(final List<String> value) {
            this.surviving = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PanickedTask build() {
            return new PanickedTask(
                    Objects.requireNonNull(this.name, "name"),
                    Objects.requireNonNull(this.helpers, "helpers"),
                    Objects.requireNonNull(this.surviving, "surviving"));
        }
    }
}
