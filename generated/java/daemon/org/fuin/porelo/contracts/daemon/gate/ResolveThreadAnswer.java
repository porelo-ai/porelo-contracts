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
 * The answer of ResolveThread.
 *
 * @param thread The member thread.
 * @param state open or resolved.
 */
public record ResolveThreadAnswer(String thread, String state) implements WireRecord {

    /** How it is read. */
    public static final Shape<ResolveThreadAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String thread = members_.required("thread", Shapes.TEXT);
                        final String state = members_.required("state", Shapes.TEXT);
                        if (!members_.sound() || thread == null || state == null) {
                            return null;
                        }
                        return new ResolveThreadAnswer(thread, state);
                    });

    /** Refuses a missing member and copies the lists. */
    public ResolveThreadAnswer {
        Objects.requireNonNull(thread, "thread");
        Objects.requireNonNull(state, "state");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ResolveThreadAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("thread", this.thread);
        document.put("state", this.state);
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
        return new Builder().thread(this.thread).state(this.state);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ResolveThreadAnswer[thread, state]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String thread;
        private @Nullable String state;

        private Builder() {}

        /**
         * Sets thread.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder thread(final String value) {
            this.thread = value;
            return this;
        }

        /**
         * Sets state.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder state(final String value) {
            this.state = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ResolveThreadAnswer build() {
            return new ResolveThreadAnswer(
                    Objects.requireNonNull(this.thread, "thread"),
                    Objects.requireNonNull(this.state, "state"));
        }
    }
}
