package org.fuin.porelo.contracts.daemon.taskcare;

import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The request of Panic.
 *
 * @param dryRun Lists what would be stopped and stops nothing.
 */
public record PanicRequest(@Nullable Boolean dryRun) implements WireRecord {

    /** How it is read. */
    public static final Shape<PanicRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Boolean dryRun = members_.optional("dryRun", Shapes.TRUTH);
                        if (!members_.sound()) {
                            return null;
                        }
                        return new PanicRequest(dryRun);
                    });

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PanicRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        if (this.dryRun != null) {
            document.put("dryRun", this.dryRun);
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
        return new Builder().dryRun(this.dryRun);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PanicRequest[dryRun]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable Boolean dryRun;

        private Builder() {}

        /**
         * Sets dryRun.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder dryRun(final @Nullable Boolean value) {
            this.dryRun = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PanicRequest build() {
            return new PanicRequest(this.dryRun);
        }
    }
}
