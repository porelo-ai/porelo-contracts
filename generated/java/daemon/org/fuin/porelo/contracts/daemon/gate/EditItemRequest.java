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
 * The request of EditItem.
 *
 * @param task The member task.
 * @param id The member id.
 * @param digest The digest the person was shown.
 * @param text The new text, whole and unescaped.
 */
public record EditItemRequest(String task, String id, String digest, String text)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<EditItemRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String task = members_.required("task", Shapes.TEXT);
                        final String id = members_.required("id", Shapes.TEXT);
                        final String digest = members_.required("digest", Shapes.TEXT);
                        final String text = members_.required("text", Shapes.TEXT);
                        if (!members_.sound()
                                || task == null
                                || id == null
                                || digest == null
                                || text == null) {
                            return null;
                        }
                        return new EditItemRequest(task, id, digest, text);
                    });

    /** Refuses a missing member and copies the lists. */
    public EditItemRequest {
        Objects.requireNonNull(task, "task");
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(digest, "digest");
        Objects.requireNonNull(text, "text");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<EditItemRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("task", this.task);
        document.put("id", this.id);
        document.put("digest", this.digest);
        document.put("text", this.text);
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
        return new Builder().task(this.task).id(this.id).digest(this.digest).text(this.text);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "EditItemRequest[task, id, digest, text]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String task;
        private @Nullable String id;
        private @Nullable String digest;
        private @Nullable String text;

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
         * Sets text.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder text(final String value) {
            this.text = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public EditItemRequest build() {
            return new EditItemRequest(
                    Objects.requireNonNull(this.task, "task"),
                    Objects.requireNonNull(this.id, "id"),
                    Objects.requireNonNull(this.digest, "digest"),
                    Objects.requireNonNull(this.text, "text"));
        }
    }
}
