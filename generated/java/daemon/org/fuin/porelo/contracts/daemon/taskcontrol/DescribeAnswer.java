package org.fuin.porelo.contracts.daemon.taskcontrol;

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
 * The answer of Describe.
 *
 * @param functions The member functions.
 * @param protections The member protections.
 */
public record DescribeAnswer(List<String> functions, List<String> protections)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<DescribeAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<String> functions =
                                members_.required("functions", Shapes.list(Shapes.TEXT));
                        final List<String> protections =
                                members_.required("protections", Shapes.list(Shapes.TEXT));
                        if (!members_.sound() || functions == null || protections == null) {
                            return null;
                        }
                        return new DescribeAnswer(functions, protections);
                    });

    /** Refuses a missing member and copies the lists. */
    public DescribeAnswer {
        functions = List.copyOf(functions);
        protections = List.copyOf(protections);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<DescribeAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("functions", this.functions);
        document.put("protections", this.protections);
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
        return new Builder().functions(this.functions).protections(this.protections);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "DescribeAnswer[functions, protections]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<String> functions;
        private @Nullable List<String> protections;

        private Builder() {}

        /**
         * Sets functions.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder functions(final List<String> value) {
            this.functions = value;
            return this;
        }

        /**
         * Sets protections.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder protections(final List<String> value) {
            this.protections = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public DescribeAnswer build() {
            return new DescribeAnswer(
                    Objects.requireNonNull(this.functions, "functions"),
                    Objects.requireNonNull(this.protections, "protections"));
        }
    }
}
