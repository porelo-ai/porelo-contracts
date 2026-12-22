package org.fuin.porelo.contracts.daemon.taskcontrol;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * One setting a repository's porelo.yml asks for that this machine has not allowed.
 *
 * @param key Where it is, as a dotted path; a list entry as path[entry]:
 *     "egress.domains[repo.example.org]".
 * @param value What it would be, as text to show. "" with removed.
 * @param was What it was when last allowed, or what the project sets; "" when it is new.
 * @param removed Whether porelo.yml takes it away (null, "!entry" or "!*").
 */
public record SettingToAllow(String key, String value, String was, boolean removed)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<SettingToAllow> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String key = members_.required("key", Shapes.TEXT);
                        final String value = members_.required("value", Shapes.TEXT);
                        final String was = members_.required("was", Shapes.TEXT);
                        final Boolean removed = members_.required("removed", Shapes.TRUTH);
                        if (!members_.sound()
                                || key == null
                                || value == null
                                || was == null
                                || removed == null) {
                            return null;
                        }
                        return new SettingToAllow(key, value, was, removed);
                    });

    /** Refuses a missing member and copies the lists. */
    public SettingToAllow {
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(value, "value");
        Objects.requireNonNull(was, "was");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<SettingToAllow> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("key", this.key);
        document.put("value", this.value);
        document.put("was", this.was);
        document.put("removed", this.removed);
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
        return new Builder().key(this.key).value(this.value).was(this.was).removed(this.removed);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "SettingToAllow[key, value, was, removed]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String key;
        private @Nullable String value;
        private @Nullable String was;
        private @Nullable Boolean removed;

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
         * Sets value.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder value(final String value) {
            this.value = value;
            return this;
        }

        /**
         * Sets was.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder was(final String value) {
            this.was = value;
            return this;
        }

        /**
         * Sets removed.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder removed(final boolean value) {
            this.removed = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public SettingToAllow build() {
            return new SettingToAllow(
                    Objects.requireNonNull(this.key, "key"),
                    Objects.requireNonNull(this.value, "value"),
                    Objects.requireNonNull(this.was, "was"),
                    Objects.requireNonNull(this.removed, "removed"));
        }
    }
}
