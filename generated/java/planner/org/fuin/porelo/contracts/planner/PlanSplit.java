package org.fuin.porelo.contracts.planner;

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
 * What became of a split.
 *
 * @param revision The plan's revision that holds it, the same one for the same split sent again,
 *     also where every issue was refused; absent while it is not known of an issue whether it
 *     stands, since the plan holds the split only once that is known of each.
 * @param issues Each issue, in the order sent.
 */
public record PlanSplit(@Nullable Long revision, List<PlanSplitResult> issues)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<PlanSplit> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Long revision = members_.optional("revision", Shapes.WHOLE);
                        final List<PlanSplitResult> issues =
                                members_.required("issues", Shapes.list(PlanSplitResult.SHAPE));
                        if (!members_.sound() || issues == null) {
                            return null;
                        }
                        return new PlanSplit(revision, issues);
                    });

    /** Refuses a missing member and copies the lists. */
    public PlanSplit {
        issues = List.copyOf(issues);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PlanSplit> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        if (this.revision != null) {
            document.put("revision", this.revision);
        }
        document.put("issues", Shapes.each(this.issues, each1 -> each1.toDocument()));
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
        return new Builder().revision(this.revision).issues(this.issues);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PlanSplit[revision, issues]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable Long revision;
        private @Nullable List<PlanSplitResult> issues;

        private Builder() {}

        /**
         * Sets revision.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder revision(final @Nullable Long value) {
            this.revision = value;
            return this;
        }

        /**
         * Sets issues.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder issues(final List<PlanSplitResult> value) {
            this.issues = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PlanSplit build() {
            return new PlanSplit(this.revision, Objects.requireNonNull(this.issues, "issues"));
        }
    }
}
