package org.fuin.porelo.contracts.adapter.agent;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The answer of Find.
 *
 * @param findings The member findings.
 */
public record FindAnswer(@Nullable List<Finding> findings) implements WireRecord {

    /** How it is read. */
    public static final Shape<FindAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<Finding> findings =
                                members_.readable("findings", Shapes.listLeavingOut(Finding.SHAPE));
                        if (!members_.sound()) {
                            return null;
                        }
                        return new FindAnswer(findings);
                    });

    /** Refuses a missing member and copies the lists. */
    public FindAnswer {
        findings = findings == null ? null : List.copyOf(findings);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<FindAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        if (this.findings != null) {
            document.put("findings", Shapes.each(this.findings, each1 -> each1.toDocument()));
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
        return new Builder().findings(this.findings);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "FindAnswer[findings]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<Finding> findings;

        private Builder() {}

        /**
         * Sets findings.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder findings(final @Nullable List<Finding> value) {
            this.findings = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public FindAnswer build() {
            return new FindAnswer(this.findings);
        }
    }
}
