package org.fuin.porelo.contracts.daemon.taskhistory;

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
 * The answer of ScreenBefore.
 *
 * @param lines The member lines.
 * @param offset Byte position where the first returned line starts: the next call's before.
 * @param atStart True when nothing older is kept.
 */
public record ScreenBeforeAnswer(List<String> lines, long offset, boolean atStart)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<ScreenBeforeAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<String> lines =
                                members_.required("lines", Shapes.list(Shapes.TEXT));
                        final Long offset = members_.required("offset", Shapes.WHOLE);
                        final Boolean atStart = members_.required("atStart", Shapes.TRUTH);
                        if (!members_.sound()
                                || lines == null
                                || offset == null
                                || atStart == null) {
                            return null;
                        }
                        return new ScreenBeforeAnswer(lines, offset, atStart);
                    });

    /** Refuses a missing member and copies the lists. */
    public ScreenBeforeAnswer {
        lines = List.copyOf(lines);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ScreenBeforeAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("lines", this.lines);
        document.put("offset", this.offset);
        document.put("atStart", this.atStart);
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
        return new Builder().lines(this.lines).offset(this.offset).atStart(this.atStart);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ScreenBeforeAnswer[lines, offset, atStart]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<String> lines;
        private @Nullable Long offset;
        private @Nullable Boolean atStart;

        private Builder() {}

        /**
         * Sets lines.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder lines(final List<String> value) {
            this.lines = value;
            return this;
        }

        /**
         * Sets offset.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder offset(final long value) {
            this.offset = value;
            return this;
        }

        /**
         * Sets atStart.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder atStart(final boolean value) {
            this.atStart = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ScreenBeforeAnswer build() {
            return new ScreenBeforeAnswer(
                    Objects.requireNonNull(this.lines, "lines"),
                    Objects.requireNonNull(this.offset, "offset"),
                    Objects.requireNonNull(this.atStart, "atStart"));
        }
    }
}
