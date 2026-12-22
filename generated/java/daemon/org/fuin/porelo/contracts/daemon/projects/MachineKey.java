package org.fuin.porelo.contracts.daemon.projects;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * This machine's message key, as a project's machine-signers names it.
 *
 * @param principal 'porelo&#64;&lt;host&gt;'.
 * @param key 'ssh-ed25519 AAAA...'.
 * @param line The machine-signers line: principal and key.
 * @param fingerprint The member fingerprint.
 */
public record MachineKey(String principal, String key, String line, String fingerprint)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<MachineKey> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String principal = members_.required("principal", Shapes.TEXT);
                        final String key = members_.required("key", Shapes.TEXT);
                        final String line = members_.required("line", Shapes.TEXT);
                        final String fingerprint = members_.required("fingerprint", Shapes.TEXT);
                        if (!members_.sound()
                                || principal == null
                                || key == null
                                || line == null
                                || fingerprint == null) {
                            return null;
                        }
                        return new MachineKey(principal, key, line, fingerprint);
                    });

    /** Refuses a missing member and copies the lists. */
    public MachineKey {
        Objects.requireNonNull(principal, "principal");
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(line, "line");
        Objects.requireNonNull(fingerprint, "fingerprint");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<MachineKey> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("principal", this.principal);
        document.put("key", this.key);
        document.put("line", this.line);
        document.put("fingerprint", this.fingerprint);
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
                .principal(this.principal)
                .key(this.key)
                .line(this.line)
                .fingerprint(this.fingerprint);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "MachineKey[principal, key, line, fingerprint]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String principal;
        private @Nullable String key;
        private @Nullable String line;
        private @Nullable String fingerprint;

        private Builder() {}

        /**
         * Sets principal.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder principal(final String value) {
            this.principal = value;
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
         * Sets line.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder line(final String value) {
            this.line = value;
            return this;
        }

        /**
         * Sets fingerprint.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder fingerprint(final String value) {
            this.fingerprint = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public MachineKey build() {
            return new MachineKey(
                    Objects.requireNonNull(this.principal, "principal"),
                    Objects.requireNonNull(this.key, "key"),
                    Objects.requireNonNull(this.line, "line"),
                    Objects.requireNonNull(this.fingerprint, "fingerprint"));
        }
    }
}
