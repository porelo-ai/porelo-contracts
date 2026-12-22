package org.fuin.porelo.contracts.adapter.agent;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * Sets JSON members of a POST request's object body before it goes upstream. The request is left as
 * it came when its body is no JSON object, is over the bound, or already holds every value set.
 *
 * @param pathSuffix The path suffix it applies to; one of the declaration's paths.
 * @param whenStream Whether it applies only to a body whose stream is true.
 * @param set The members to set, by dot-separated path of object keys, with their values, which may
 *     be any JSON value but null; a missing object on the path is created. At least one. They are
 *     written into a provider's request.
 */
public record UsageRewrite(
        String pathSuffix, @Nullable Boolean whenStream, Map<String, @Nullable Object> set)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<UsageRewrite> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String pathSuffix = members_.required("pathSuffix", Shapes.TEXT);
                        final Boolean whenStream = members_.optional("whenStream", Shapes.TRUTH);
                        final Map<String, @Nullable Object> set =
                                members_.required("set", Shapes.freeObject());
                        if (!members_.sound() || pathSuffix == null || set == null) {
                            return null;
                        }
                        return new UsageRewrite(pathSuffix, whenStream, set);
                    });

    /** Refuses a missing member and copies the lists. */
    public UsageRewrite {
        Objects.requireNonNull(pathSuffix, "pathSuffix");
        set = Shapes.copy(set);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<UsageRewrite> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("pathSuffix", this.pathSuffix);
        if (this.whenStream != null) {
            document.put("whenStream", this.whenStream);
        }
        document.put("set", this.set);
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
        return new Builder().pathSuffix(this.pathSuffix).whenStream(this.whenStream).set(this.set);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "UsageRewrite[pathSuffix, whenStream, set]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String pathSuffix;
        private @Nullable Boolean whenStream;
        private @Nullable Map<String, @Nullable Object> set;

        private Builder() {}

        /**
         * Sets pathSuffix.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder pathSuffix(final String value) {
            this.pathSuffix = value;
            return this;
        }

        /**
         * Sets whenStream.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder whenStream(final @Nullable Boolean value) {
            this.whenStream = value;
            return this;
        }

        /**
         * Sets set.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder set(final Map<String, @Nullable Object> value) {
            this.set = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public UsageRewrite build() {
            return new UsageRewrite(
                    Objects.requireNonNull(this.pathSuffix, "pathSuffix"),
                    this.whenStream,
                    Objects.requireNonNull(this.set, "set"));
        }
    }
}
