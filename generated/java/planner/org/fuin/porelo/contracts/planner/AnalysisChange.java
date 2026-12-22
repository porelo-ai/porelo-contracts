package org.fuin.porelo.contracts.planner;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The record AnalysisChange.
 *
 * @param revision The member revision.
 * @param line The member line.
 */
public record AnalysisChange(long revision, String line) implements WireRecord {

    /** How it is read. */
    public static final Shape<AnalysisChange> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Long revision = members_.required("revision", Shapes.WHOLE);
                        final String line = members_.required("line", Shapes.TEXT);
                        if (!members_.sound() || revision == null || line == null) {
                            return null;
                        }
                        return new AnalysisChange(revision, line);
                    });

    /** Refuses a missing member and copies the lists. */
    public AnalysisChange {
        Objects.requireNonNull(line, "line");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<AnalysisChange> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("revision", this.revision);
        document.put("line", this.line);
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
        return new Builder().revision(this.revision).line(this.line);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "AnalysisChange[revision, line]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable Long revision;
        private @Nullable String line;

        private Builder() {}

        /**
         * Sets revision.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder revision(final long value) {
            this.revision = value;
            return this;
        }

        /**
         * Sets line.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder line(final String value) {
            this.line = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public AnalysisChange build() {
            return new AnalysisChange(
                    Objects.requireNonNull(this.revision, "revision"),
                    Objects.requireNonNull(this.line, "line"));
        }
    }
}
