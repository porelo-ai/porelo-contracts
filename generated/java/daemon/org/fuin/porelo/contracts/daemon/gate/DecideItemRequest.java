package org.fuin.porelo.contracts.daemon.gate;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The request of DecideItem.
 *
 * @param task The member task.
 * @param id The member id.
 * @param digest The digest the decider was shown.
 * @param decision What is decided about a held item. One of `release`, `refuse`, `pass`, `dismiss`.
 */
public record DecideItemRequest(String task, String id, String digest, DecideItemDecision decision)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<DecideItemRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String task = members_.required("task", Shapes.TEXT);
                        final String id = members_.required("id", Shapes.TEXT);
                        final String digest = members_.required("digest", Shapes.TEXT);
                        final DecideItemDecision decision =
                                members_.required("decision", Shapes.word(DecideItemDecision::of));
                        if (!members_.sound()
                                || task == null
                                || id == null
                                || digest == null
                                || decision == null) {
                            return null;
                        }
                        return new DecideItemRequest(task, id, digest, decision);
                    });

    /** Refuses a missing member and copies the lists. */
    public DecideItemRequest {
        Objects.requireNonNull(task, "task");
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(digest, "digest");
        Objects.requireNonNull(decision, "decision");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<DecideItemRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("task", this.task);
        document.put("id", this.id);
        document.put("digest", this.digest);
        document.put("decision", this.decision.text());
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
                .task(this.task)
                .id(this.id)
                .digest(this.digest)
                .decision(this.decision);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "DecideItemRequest[task, id, digest, decision]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String task;
        private @Nullable String id;
        private @Nullable String digest;
        private @Nullable DecideItemDecision decision;

        private Builder() {}

        /**
         * Sets task.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder task(final String value) {
            this.task = value;
            return this;
        }

        /**
         * Sets id.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder id(final String value) {
            this.id = value;
            return this;
        }

        /**
         * Sets digest.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder digest(final String value) {
            this.digest = value;
            return this;
        }

        /**
         * Sets decision.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder decision(final DecideItemDecision value) {
            this.decision = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public DecideItemRequest build() {
            return new DecideItemRequest(
                    Objects.requireNonNull(this.task, "task"),
                    Objects.requireNonNull(this.id, "id"),
                    Objects.requireNonNull(this.digest, "digest"),
                    Objects.requireNonNull(this.decision, "decision"));
        }
    }
}
