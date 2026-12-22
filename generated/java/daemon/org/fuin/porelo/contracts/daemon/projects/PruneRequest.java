package org.fuin.porelo.contracts.daemon.projects;

import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The request of Prune.
 *
 * @param apply Remove what is found. Without it nothing is removed.
 * @param includingWork Remove what holds work nobody has looked at too.
 */
public record PruneRequest(@Nullable Boolean apply, @Nullable Boolean includingWork)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<PruneRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Boolean apply = members_.optional("apply", Shapes.TRUTH);
                        final Boolean includingWork =
                                members_.optional("includingWork", Shapes.TRUTH);
                        if (!members_.sound()) {
                            return null;
                        }
                        return new PruneRequest(apply, includingWork);
                    });

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PruneRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        if (this.apply != null) {
            document.put("apply", this.apply);
        }
        if (this.includingWork != null) {
            document.put("includingWork", this.includingWork);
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
        return new Builder().apply(this.apply).includingWork(this.includingWork);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PruneRequest[apply, includingWork]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable Boolean apply;
        private @Nullable Boolean includingWork;

        private Builder() {}

        /**
         * Sets apply.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder apply(final @Nullable Boolean value) {
            this.apply = value;
            return this;
        }

        /**
         * Sets includingWork.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder includingWork(final @Nullable Boolean value) {
            this.includingWork = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PruneRequest build() {
            return new PruneRequest(this.apply, this.includingWork);
        }
    }
}
