package org.fuin.porelo.contracts.daemon.agents;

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
 * The answer of Models.
 *
 * @param models The member models.
 * @param from "provider" when the provider's list answered, "agent" for the selected agent's
 *     declared list for this provider, "none" when neither gives a list (then models is empty, and
 *     a client offers the model as text). A failed ask stays ModelsFailed when no matching agent
 *     list exists.
 * @param readAt ISO-8601 time the list was read, or the static agent list was answered.
 */
public record ModelsAnswer(List<Model> models, String from, String readAt) implements WireRecord {

    /** How it is read. */
    public static final Shape<ModelsAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<Model> models =
                                members_.required("models", Shapes.list(Model.SHAPE));
                        final String from = members_.required("from", Shapes.TEXT);
                        final String readAt = members_.required("readAt", Shapes.TEXT);
                        if (!members_.sound() || models == null || from == null || readAt == null) {
                            return null;
                        }
                        return new ModelsAnswer(models, from, readAt);
                    });

    /** Refuses a missing member and copies the lists. */
    public ModelsAnswer {
        models = List.copyOf(models);
        Objects.requireNonNull(from, "from");
        Objects.requireNonNull(readAt, "readAt");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ModelsAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("models", Shapes.each(this.models, each1 -> each1.toDocument()));
        document.put("from", this.from);
        document.put("readAt", this.readAt);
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
        return new Builder().models(this.models).from(this.from).readAt(this.readAt);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ModelsAnswer[models, from, readAt]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<Model> models;
        private @Nullable String from;
        private @Nullable String readAt;

        private Builder() {}

        /**
         * Sets models.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder models(final List<Model> value) {
            this.models = value;
            return this;
        }

        /**
         * Sets from.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder from(final String value) {
            this.from = value;
            return this;
        }

        /**
         * Sets readAt.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder readAt(final String value) {
            this.readAt = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ModelsAnswer build() {
            return new ModelsAnswer(
                    Objects.requireNonNull(this.models, "models"),
                    Objects.requireNonNull(this.from, "from"),
                    Objects.requireNonNull(this.readAt, "readAt"));
        }
    }
}
