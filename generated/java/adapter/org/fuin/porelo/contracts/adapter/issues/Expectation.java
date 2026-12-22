package org.fuin.porelo.contracts.adapter.issues;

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
 * The version of an issue the caller saw and the parts it relies on.
 *
 * @param issue The member issue.
 * @param seen The member seen.
 * @param parts The member parts.
 */
public record Expectation(String issue, String seen, List<Part> parts) implements WireRecord {

    /** How it is read. */
    public static final Shape<Expectation> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String issue = members_.required("issue", Shapes.TEXT);
                        final String seen = members_.required("seen", Shapes.TEXT);
                        final List<Part> parts =
                                members_.required("parts", Shapes.list(Part.SHAPE));
                        if (!members_.sound() || issue == null || seen == null || parts == null) {
                            return null;
                        }
                        return new Expectation(issue, seen, parts);
                    });

    /** Refuses a missing member and copies the lists. */
    public Expectation {
        Objects.requireNonNull(issue, "issue");
        Objects.requireNonNull(seen, "seen");
        parts = List.copyOf(parts);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<Expectation> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("issue", this.issue);
        document.put("seen", this.seen);
        document.put("parts", Shapes.each(this.parts, each1 -> each1.toDocument()));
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
        return new Builder().issue(this.issue).seen(this.seen).parts(this.parts);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "Expectation[issue, seen, parts]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String issue;
        private @Nullable String seen;
        private @Nullable List<Part> parts;

        private Builder() {}

        /**
         * Sets issue.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder issue(final String value) {
            this.issue = value;
            return this;
        }

        /**
         * Sets seen.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder seen(final String value) {
            this.seen = value;
            return this;
        }

        /**
         * Sets parts.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder parts(final List<Part> value) {
            this.parts = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public Expectation build() {
            return new Expectation(
                    Objects.requireNonNull(this.issue, "issue"),
                    Objects.requireNonNull(this.seen, "seen"),
                    Objects.requireNonNull(this.parts, "parts"));
        }
    }
}
