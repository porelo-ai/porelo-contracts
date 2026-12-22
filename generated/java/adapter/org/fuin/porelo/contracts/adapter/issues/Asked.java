package org.fuin.porelo.contracts.adapter.issues;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * An issue answered by the reference it was asked by, which stays the key even for a scope renamed
 * since.
 *
 * @param asked The member asked.
 * @param issue One issue as the tracker shows it. fields holds each board field's value by the
 *     field's name.
 */
public record Asked(String asked, Issue issue) implements WireRecord {

    /** How it is read. */
    public static final Shape<Asked> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String asked = members_.required("asked", Shapes.TEXT);
                        final Issue issue = members_.required("issue", Issue.SHAPE);
                        if (!members_.sound() || asked == null || issue == null) {
                            return null;
                        }
                        return new Asked(asked, issue);
                    });

    /** Refuses a missing member and copies the lists. */
    public Asked {
        Objects.requireNonNull(asked, "asked");
        Objects.requireNonNull(issue, "issue");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<Asked> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("asked", this.asked);
        document.put("issue", this.issue.toDocument());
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
        return new Builder().asked(this.asked).issue(this.issue);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "Asked[asked, issue]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String asked;
        private @Nullable Issue issue;

        private Builder() {}

        /**
         * Sets asked.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder asked(final String value) {
            this.asked = value;
            return this;
        }

        /**
         * Sets issue.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder issue(final Issue value) {
            this.issue = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public Asked build() {
            return new Asked(
                    Objects.requireNonNull(this.asked, "asked"),
                    Objects.requireNonNull(this.issue, "issue"));
        }
    }
}
