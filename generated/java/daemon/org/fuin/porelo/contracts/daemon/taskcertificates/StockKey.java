package org.fuin.porelo.contracts.daemon.taskcertificates;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * A key of a stock: the task name Porelo chose for it (ahead-&lt;8 hex&gt;), its principal
 * task:&lt;project&gt;:&lt;name&gt;, its public key in OpenSSH form, and the key id its certificate
 * carries, porelo task &lt;name&gt; by &lt;login&gt;, as every certificate of a task does and a
 * host checks.
 *
 * @param name The member name.
 * @param principal The member principal.
 * @param key The member key.
 * @param key_id The member key_id.
 * @param until The latest end its certificate may have, ISO-8601 UTC. A key an earlier call made
 *     keeps the until of that call, so it can be earlier than the one asked for now, and
 *     CertifyStock refuses a certificate that ends later. Every daemon that serves 1.3 names it for
 *     each wanted key. Absent, the daemon is older, and whether a kept key takes the end asked for
 *     now is not known.
 */
public record StockKey(
        String name, String principal, String key, String key_id, @Nullable String until)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<StockKey> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String name = members_.required("name", Shapes.TEXT);
                        final String principal = members_.required("principal", Shapes.TEXT);
                        final String key = members_.required("key", Shapes.TEXT);
                        final String key_id = members_.required("key_id", Shapes.TEXT);
                        final String until = members_.optional("until", Shapes.TEXT);
                        if (!members_.sound()
                                || name == null
                                || principal == null
                                || key == null
                                || key_id == null) {
                            return null;
                        }
                        return new StockKey(name, principal, key, key_id, until);
                    });

    /** Refuses a missing member and copies the lists. */
    public StockKey {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(principal, "principal");
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(key_id, "key_id");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<StockKey> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("name", this.name);
        document.put("principal", this.principal);
        document.put("key", this.key);
        document.put("key_id", this.key_id);
        if (this.until != null) {
            document.put("until", this.until);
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
        return new Builder()
                .name(this.name)
                .principal(this.principal)
                .key(this.key)
                .key_id(this.key_id)
                .until(this.until);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "StockKey[name, principal, key, key_id, until]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String name;
        private @Nullable String principal;
        private @Nullable String key;
        private @Nullable String key_id;
        private @Nullable String until;

        private Builder() {}

        /**
         * Sets name.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder name(final String value) {
            this.name = value;
            return this;
        }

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
         * Sets key_id.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder key_id(final String value) {
            this.key_id = value;
            return this;
        }

        /**
         * Sets until.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder until(final @Nullable String value) {
            this.until = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public StockKey build() {
            return new StockKey(
                    Objects.requireNonNull(this.name, "name"),
                    Objects.requireNonNull(this.principal, "principal"),
                    Objects.requireNonNull(this.key, "key"),
                    Objects.requireNonNull(this.key_id, "key_id"),
                    this.until);
        }
    }
}
