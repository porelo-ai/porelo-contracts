package org.fuin.porelo.contracts.adapter.admin;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * One deploy key of a repository.
 *
 * @param id The member id.
 * @param title The member title.
 * @param key The member key.
 * @param readOnly The member readOnly.
 */
public record DeployKey(String id, String title, String key, boolean readOnly)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<DeployKey> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String id = members_.required("id", Shapes.TEXT);
                        final String title = members_.required("title", Shapes.TEXT);
                        final String key = members_.required("key", Shapes.TEXT);
                        final Boolean readOnly = members_.required("readOnly", Shapes.TRUTH);
                        if (!members_.sound()
                                || id == null
                                || title == null
                                || key == null
                                || readOnly == null) {
                            return null;
                        }
                        return new DeployKey(id, title, key, readOnly);
                    });

    /** Refuses a missing member and copies the lists. */
    public DeployKey {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(title, "title");
        Objects.requireNonNull(key, "key");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<DeployKey> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("id", this.id);
        document.put("title", this.title);
        document.put("key", this.key);
        document.put("readOnly", this.readOnly);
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
        return new Builder().id(this.id).title(this.title).key(this.key).readOnly(this.readOnly);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "DeployKey[id, title, key, readOnly]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String id;
        private @Nullable String title;
        private @Nullable String key;
        private @Nullable Boolean readOnly;

        private Builder() {}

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
         * Sets title.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder title(final String value) {
            this.title = value;
            return this;
        }

        /**
         * Sets key.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder key(final String value) {
            this.key = value;
            return this;
        }

        /**
         * Sets readOnly.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder readOnly(final boolean value) {
            this.readOnly = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public DeployKey build() {
            return new DeployKey(
                    Objects.requireNonNull(this.id, "id"),
                    Objects.requireNonNull(this.title, "title"),
                    Objects.requireNonNull(this.key, "key"),
                    Objects.requireNonNull(this.readOnly, "readOnly"));
        }
    }
}
