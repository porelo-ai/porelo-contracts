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
 * An analysis after a block of the person's answers.
 *
 * @param analysis An analysis as it stands.
 * @param answeredAlready The keys of the block's questions that were answered already, such as on
 *     an agent's console, in the order the block sent them: what the block says to them is dropped,
 *     and the answer given before stands. Empty where none was.
 */
public record AnalysisAnswered(Analysis analysis, List<String> answeredAlready)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<AnalysisAnswered> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Analysis analysis = members_.required("analysis", Analysis.SHAPE);
                        final List<String> answeredAlready =
                                members_.required("answeredAlready", Shapes.list(Shapes.TEXT));
                        if (!members_.sound() || analysis == null || answeredAlready == null) {
                            return null;
                        }
                        return new AnalysisAnswered(analysis, answeredAlready);
                    });

    /** Refuses a missing member and copies the lists. */
    public AnalysisAnswered {
        Objects.requireNonNull(analysis, "analysis");
        answeredAlready = List.copyOf(answeredAlready);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<AnalysisAnswered> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("analysis", this.analysis.toDocument());
        document.put("answeredAlready", this.answeredAlready);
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
        return new Builder().analysis(this.analysis).answeredAlready(this.answeredAlready);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "AnalysisAnswered[analysis, answeredAlready]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable Analysis analysis;
        private @Nullable List<String> answeredAlready;

        private Builder() {}

        /**
         * Sets analysis.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder analysis(final Analysis value) {
            this.analysis = value;
            return this;
        }

        /**
         * Sets answeredAlready.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder answeredAlready(final List<String> value) {
            this.answeredAlready = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public AnalysisAnswered build() {
            return new AnalysisAnswered(
                    Objects.requireNonNull(this.analysis, "analysis"),
                    Objects.requireNonNull(this.answeredAlready, "answeredAlready"));
        }
    }
}
