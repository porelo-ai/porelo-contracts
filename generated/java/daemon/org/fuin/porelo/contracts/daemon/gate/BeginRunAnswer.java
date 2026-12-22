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
 * The answer of BeginRun.
 *
 * @param run The member run.
 * @param head The member head.
 */
public record BeginRunAnswer(long run, String head) implements WireRecord {

    /** How it is read. */
    public static final Shape<BeginRunAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Long run = members_.required("run", Shapes.WHOLE);
                        final String head = members_.required("head", Shapes.TEXT);
                        if (!members_.sound() || run == null || head == null) {
                            return null;
                        }
                        return new BeginRunAnswer(run, head);
                    });

    /** Refuses a missing member and copies the lists. */
    public BeginRunAnswer {
        Objects.requireNonNull(head, "head");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<BeginRunAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("run", this.run);
        document.put("head", this.head);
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
        return new Builder().run(this.run).head(this.head);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "BeginRunAnswer[run, head]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable Long run;
        private @Nullable String head;

        private Builder() {}

        /**
         * Sets run.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder run(final long value) {
            this.run = value;
            return this;
        }

        /**
         * Sets head.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder head(final String value) {
            this.head = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public BeginRunAnswer build() {
            return new BeginRunAnswer(
                    Objects.requireNonNull(this.run, "run"),
                    Objects.requireNonNull(this.head, "head"));
        }
    }
}
