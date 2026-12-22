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
 * The answer of Providers.
 *
 * @param providers The member providers.
 * @param readable Whether the vault could be read at all. False means locked or undecryptable, and
 *     then 'authenticated' below is unknown rather than false - the same distinction Credentials
 *     draws, for the same reason: "we cannot tell you until you unlock it" and "there is none" send
 *     a person to different places.
 */
public record ProvidersAnswer(List<Provider> providers, boolean readable) implements WireRecord {

    /** How it is read. */
    public static final Shape<ProvidersAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<Provider> providers =
                                members_.required("providers", Shapes.list(Provider.SHAPE));
                        final Boolean readable = members_.required("readable", Shapes.TRUTH);
                        if (!members_.sound() || providers == null || readable == null) {
                            return null;
                        }
                        return new ProvidersAnswer(providers, readable);
                    });

    /** Refuses a missing member and copies the lists. */
    public ProvidersAnswer {
        providers = List.copyOf(providers);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ProvidersAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("providers", Shapes.each(this.providers, each1 -> each1.toDocument()));
        document.put("readable", this.readable);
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
        return new Builder().providers(this.providers).readable(this.readable);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ProvidersAnswer[providers, readable]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<Provider> providers;
        private @Nullable Boolean readable;

        private Builder() {}

        /**
         * Sets providers.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder providers(final List<Provider> value) {
            this.providers = value;
            return this;
        }

        /**
         * Sets readable.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder readable(final boolean value) {
            this.readable = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ProvidersAnswer build() {
            return new ProvidersAnswer(
                    Objects.requireNonNull(this.providers, "providers"),
                    Objects.requireNonNull(this.readable, "readable"));
        }
    }
}
