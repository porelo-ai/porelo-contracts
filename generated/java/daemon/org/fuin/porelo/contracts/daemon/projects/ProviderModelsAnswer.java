package org.fuin.porelo.contracts.daemon.projects;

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
 * The answer of ProviderModels.
 *
 * @param models The member models.
 */
public record ProviderModelsAnswer(List<ProviderModel> models) implements WireRecord {

    /** How it is read. */
    public static final Shape<ProviderModelsAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<ProviderModel> models =
                                members_.required("models", Shapes.list(ProviderModel.SHAPE));
                        if (!members_.sound() || models == null) {
                            return null;
                        }
                        return new ProviderModelsAnswer(models);
                    });

    /** Refuses a missing member and copies the lists. */
    public ProviderModelsAnswer {
        models = List.copyOf(models);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ProviderModelsAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("models", Shapes.each(this.models, each1 -> each1.toDocument()));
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
        return new Builder().models(this.models);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ProviderModelsAnswer[models]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<ProviderModel> models;

        private Builder() {}

        /**
         * Sets models.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder models(final List<ProviderModel> value) {
            this.models = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ProviderModelsAnswer build() {
            return new ProviderModelsAnswer(Objects.requireNonNull(this.models, "models"));
        }
    }
}
