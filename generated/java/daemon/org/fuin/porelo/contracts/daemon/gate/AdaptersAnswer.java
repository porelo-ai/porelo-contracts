package org.fuin.porelo.contracts.daemon.gate;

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
 * The answer of Adapters.
 *
 * @param adapters The member adapters.
 */
public record AdaptersAnswer(List<AdapterInfo> adapters) implements WireRecord {

    /** How it is read. */
    public static final Shape<AdaptersAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<AdapterInfo> adapters =
                                members_.required("adapters", Shapes.list(AdapterInfo.SHAPE));
                        if (!members_.sound() || adapters == null) {
                            return null;
                        }
                        return new AdaptersAnswer(adapters);
                    });

    /** Refuses a missing member and copies the lists. */
    public AdaptersAnswer {
        adapters = List.copyOf(adapters);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<AdaptersAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("adapters", Shapes.each(this.adapters, each1 -> each1.toDocument()));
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
        return new Builder().adapters(this.adapters);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "AdaptersAnswer[adapters]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<AdapterInfo> adapters;

        private Builder() {}

        /**
         * Sets adapters.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder adapters(final List<AdapterInfo> value) {
            this.adapters = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public AdaptersAnswer build() {
            return new AdaptersAnswer(Objects.requireNonNull(this.adapters, "adapters"));
        }
    }
}
