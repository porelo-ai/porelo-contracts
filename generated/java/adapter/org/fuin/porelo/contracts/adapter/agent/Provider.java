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
 * What an agent says about the providers it can drive.
 *
 * @param dialect Wire format the agent speaks, or "native" when it speaks whatever the provider's
 *     own is. Absent, the agent is read as one that cannot be redirected.
 * @param default_ Provider used when the operator names none; absent when one must be chosen.
 * @param endpoint What the agent is able to address the proxy as; absent means "socket".
 * @param socketEnvironment Variable naming the unix socket.
 * @param baseUrlEnvironment Variable naming the endpoint URL.
 * @param addsPath Whether the agent adds the dialect's path to its base URL itself, so that the
 *     variable is given the address alone. True needs baseUrlEnvironment.
 * @param dialects Other wire formats the agent speaks, in preference order after dialect, by name.
 * @param knows The providers a "native" agent recognizes by name; only such an agent lists any.
 *     Empty or absent when it does not say, and is paired with every provider.
 */
public record Provider(
        @Nullable String dialect,
        @Nullable String default_,
        @Nullable ProviderEndpoint endpoint,
        @Nullable String socketEnvironment,
        @Nullable String baseUrlEnvironment,
        @Nullable Boolean addsPath,
        @Nullable Map<String, Dialect> dialects,
        @Nullable List<String> knows)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<Provider> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String dialect = members_.optional("dialect", Shapes.TEXT);
                        final String default_ = members_.optional("default", Shapes.TEXT);
                        final ProviderEndpoint endpoint =
                                members_.optional("endpoint", Shapes.word(ProviderEndpoint::of));
                        final String socketEnvironment =
                                members_.optional("socketEnvironment", Shapes.TEXT);
                        final String baseUrlEnvironment =
                                members_.optional("baseUrlEnvironment", Shapes.TEXT);
                        final Boolean addsPath = members_.optional("addsPath", Shapes.TRUTH);
                        final Map<String, Dialect> dialects =
                                members_.optional("dialects", Shapes.map(Dialect.SHAPE));
                        final List<String> knows =
                                members_.optional("knows", Shapes.list(Shapes.TEXT));
                        if (!members_.sound()) {
                            return null;
                        }
                        return new Provider(
                                dialect,
                                default_,
                                endpoint,
                                socketEnvironment,
                                baseUrlEnvironment,
                                addsPath,
                                dialects,
                                knows);
                    });

    /** Refuses a missing member and copies the lists. */
    public Provider {
        dialects = dialects == null ? null : Shapes.copy(dialects);
        knows = knows == null ? null : List.copyOf(knows);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<Provider> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        if (this.dialect != null) {
            document.put("dialect", this.dialect);
        }
        if (this.default_ != null) {
            document.put("default", this.default_);
        }
        if (this.endpoint != null) {
            document.put("endpoint", this.endpoint.text());
        }
        if (this.socketEnvironment != null) {
            document.put("socketEnvironment", this.socketEnvironment);
        }
        if (this.baseUrlEnvironment != null) {
            document.put("baseUrlEnvironment", this.baseUrlEnvironment);
        }
        if (this.addsPath != null) {
            document.put("addsPath", this.addsPath);
        }
        if (this.dialects != null) {
            document.put("dialects", Shapes.eachValue(this.dialects, each1 -> each1.toDocument()));
        }
        if (this.knows != null) {
            document.put("knows", this.knows);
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
        return new Builder()
                .dialect(this.dialect)
                .default_(this.default_)
                .endpoint(this.endpoint)
                .socketEnvironment(this.socketEnvironment)
                .baseUrlEnvironment(this.baseUrlEnvironment)
                .addsPath(this.addsPath)
                .dialects(this.dialects)
                .knows(this.knows);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "Provider[dialect, default_, endpoint, socketEnvironment, baseUrlEnvironment,"
                   + " addsPath, dialects, knows]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String dialect;
        private @Nullable String default_;
        private @Nullable ProviderEndpoint endpoint;
        private @Nullable String socketEnvironment;
        private @Nullable String baseUrlEnvironment;
        private @Nullable Boolean addsPath;
        private @Nullable Map<String, Dialect> dialects;
        private @Nullable List<String> knows;

        private Builder() {}

        /**
         * Sets dialect.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder dialect(final @Nullable String value) {
            this.dialect = value;
            return this;
        }

        /**
         * Sets default_.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder default_(final @Nullable String value) {
            this.default_ = value;
            return this;
        }

        /**
         * Sets endpoint.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder endpoint(final @Nullable ProviderEndpoint value) {
            this.endpoint = value;
            return this;
        }

        /**
         * Sets socketEnvironment.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder socketEnvironment(final @Nullable String value) {
            this.socketEnvironment = value;
            return this;
        }

        /**
         * Sets baseUrlEnvironment.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder baseUrlEnvironment(final @Nullable String value) {
            this.baseUrlEnvironment = value;
            return this;
        }

        /**
         * Sets addsPath.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder addsPath(final @Nullable Boolean value) {
            this.addsPath = value;
            return this;
        }

        /**
         * Sets dialects.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder dialects(final @Nullable Map<String, Dialect> value) {
            this.dialects = value;
            return this;
        }

        /**
         * Sets knows.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder knows(final @Nullable List<String> value) {
            this.knows = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public Provider build() {
            return new Provider(
                    this.dialect,
                    this.default_,
                    this.endpoint,
                    this.socketEnvironment,
                    this.baseUrlEnvironment,
                    this.addsPath,
                    this.dialects,
                    this.knows);
        }
    }
}
