package org.fuin.porelo.contracts.daemon.projects;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * One provider's model, as a start that names none settles it.
 *
 * @param provider The provider, by the name Providers reports.
 * @param model The model's id. "" when nothing names one, and the agent runs on its own default.
 * @param label What a person is shown for it, as the file that named it gives it. "" when it gives
 *     none: a repository's model takes no label from project.yml's.
 * @param from "repository", "project", or "agent" when nothing names one.
 */
public record ProviderModel(String provider, String model, String label, String from)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<ProviderModel> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String provider = members_.required("provider", Shapes.TEXT);
                        final String model = members_.required("model", Shapes.TEXT);
                        final String label = members_.required("label", Shapes.TEXT);
                        final String from = members_.required("from", Shapes.TEXT);
                        if (!members_.sound()
                                || provider == null
                                || model == null
                                || label == null
                                || from == null) {
                            return null;
                        }
                        return new ProviderModel(provider, model, label, from);
                    });

    /** Refuses a missing member and copies the lists. */
    public ProviderModel {
        Objects.requireNonNull(provider, "provider");
        Objects.requireNonNull(model, "model");
        Objects.requireNonNull(label, "label");
        Objects.requireNonNull(from, "from");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ProviderModel> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("provider", this.provider);
        document.put("model", this.model);
        document.put("label", this.label);
        document.put("from", this.from);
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
        return new Builder()
                .provider(this.provider)
                .model(this.model)
                .label(this.label)
                .from(this.from);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ProviderModel[provider, model, label, from]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String provider;
        private @Nullable String model;
        private @Nullable String label;
        private @Nullable String from;

        private Builder() {}

        /**
         * Sets provider.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder provider(final String value) {
            this.provider = value;
            return this;
        }

        /**
         * Sets model.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder model(final String value) {
            this.model = value;
            return this;
        }

        /**
         * Sets label.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder label(final String value) {
            this.label = value;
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
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ProviderModel build() {
            return new ProviderModel(
                    Objects.requireNonNull(this.provider, "provider"),
                    Objects.requireNonNull(this.model, "model"),
                    Objects.requireNonNull(this.label, "label"),
                    Objects.requireNonNull(this.from, "from"));
        }
    }
}
