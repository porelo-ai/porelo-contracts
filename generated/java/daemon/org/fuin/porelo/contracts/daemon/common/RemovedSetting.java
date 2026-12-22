package org.fuin.porelo.contracts.daemon.common;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * Something a later source took away from what the project sets, and which source did.
 *
 * @param key As SettingToAllow.key.
 * @param by The source that removed it: "porelo.yml of &lt;repository&gt;" or "the local override".
 */
public record RemovedSetting(String key, String by) implements WireRecord {

    /** How it is read. */
    public static final Shape<RemovedSetting> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String key = members_.required("key", Shapes.TEXT);
                        final String by = members_.required("by", Shapes.TEXT);
                        if (!members_.sound() || key == null || by == null) {
                            return null;
                        }
                        return new RemovedSetting(key, by);
                    });

    /** Refuses a missing member and copies the lists. */
    public RemovedSetting {
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(by, "by");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<RemovedSetting> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("key", this.key);
        document.put("by", this.by);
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
        return new Builder().key(this.key).by(this.by);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "RemovedSetting[key, by]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String key;
        private @Nullable String by;

        private Builder() {}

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
         * Sets by.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder by(final String value) {
            this.by = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public RemovedSetting build() {
            return new RemovedSetting(
                    Objects.requireNonNull(this.key, "key"), Objects.requireNonNull(this.by, "by"));
        }
    }
}
