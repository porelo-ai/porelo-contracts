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
 * One run that reviewed a push.
 *
 * @param name The member name.
 * @param completeness How completely it reviewed: complete, partial, failed or unknown.
 * @param findings How many findings it gave.
 */
public record ReviewRun(String name, String completeness, long findings) implements WireRecord {

    /** How it is read. */
    public static final Shape<ReviewRun> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String name = members_.required("name", Shapes.TEXT);
                        final String completeness = members_.required("completeness", Shapes.TEXT);
                        final Long findings = members_.required("findings", Shapes.WHOLE);
                        if (!members_.sound()
                                || name == null
                                || completeness == null
                                || findings == null) {
                            return null;
                        }
                        return new ReviewRun(name, completeness, findings);
                    });

    /** Refuses a missing member and copies the lists. */
    public ReviewRun {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(completeness, "completeness");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ReviewRun> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("name", this.name);
        document.put("completeness", this.completeness);
        document.put("findings", this.findings);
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
                .name(this.name)
                .completeness(this.completeness)
                .findings(this.findings);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ReviewRun[name, completeness, findings]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String name;
        private @Nullable String completeness;
        private @Nullable Long findings;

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
         * Sets completeness.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder completeness(final String value) {
            this.completeness = value;
            return this;
        }

        /**
         * Sets findings.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder findings(final long value) {
            this.findings = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ReviewRun build() {
            return new ReviewRun(
                    Objects.requireNonNull(this.name, "name"),
                    Objects.requireNonNull(this.completeness, "completeness"),
                    Objects.requireNonNull(this.findings, "findings"));
        }
    }
}
