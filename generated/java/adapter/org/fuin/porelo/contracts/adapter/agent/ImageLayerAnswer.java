package org.fuin.porelo.contracts.adapter.agent;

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
 * The answer of ImageLayer.
 *
 * @param asRoot The member asRoot.
 * @param asAgent The member asAgent.
 */
public record ImageLayerAnswer(List<String> asRoot, List<String> asAgent) implements WireRecord {

    /** How it is read. */
    public static final Shape<ImageLayerAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<String> asRoot =
                                members_.required("asRoot", Shapes.list(Shapes.TEXT));
                        final List<String> asAgent =
                                members_.required("asAgent", Shapes.list(Shapes.TEXT));
                        if (!members_.sound() || asRoot == null || asAgent == null) {
                            return null;
                        }
                        return new ImageLayerAnswer(asRoot, asAgent);
                    });

    /** Refuses a missing member and copies the lists. */
    public ImageLayerAnswer {
        asRoot = List.copyOf(asRoot);
        asAgent = List.copyOf(asAgent);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ImageLayerAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("asRoot", this.asRoot);
        document.put("asAgent", this.asAgent);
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
        return new Builder().asRoot(this.asRoot).asAgent(this.asAgent);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ImageLayerAnswer[asRoot, asAgent]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<String> asRoot;
        private @Nullable List<String> asAgent;

        private Builder() {}

        /**
         * Sets asRoot.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder asRoot(final List<String> value) {
            this.asRoot = value;
            return this;
        }

        /**
         * Sets asAgent.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder asAgent(final List<String> value) {
            this.asAgent = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ImageLayerAnswer build() {
            return new ImageLayerAnswer(
                    Objects.requireNonNull(this.asRoot, "asRoot"),
                    Objects.requireNonNull(this.asAgent, "asAgent"));
        }
    }
}
