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
 * Whose credential it is. A task's credential is never another task's, a project's never a
 * person's.
 *
 * @param kind PERSON, TASK, PROJECT, HOST or ORGANIZATION. Read as a string; a new one is never an
 *     error.
 * @param identity A task's id or a project's name; absent for PERSON, HOST and ORGANIZATION.
 */
public record CredentialHolder(String kind, @Nullable String identity) implements WireRecord {

    /** How it is read. */
    public static final Shape<CredentialHolder> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String kind = members_.required("kind", Shapes.TEXT);
                        final String identity = members_.optional("identity", Shapes.TEXT);
                        if (!members_.sound() || kind == null) {
                            return null;
                        }
                        return new CredentialHolder(kind, identity);
                    });

    /** Refuses a missing member and copies the lists. */
    public CredentialHolder {
        Objects.requireNonNull(kind, "kind");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<CredentialHolder> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("kind", this.kind);
        if (this.identity != null) {
            document.put("identity", this.identity);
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
        return new Builder().kind(this.kind).identity(this.identity);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "CredentialHolder[kind, identity]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String kind;
        private @Nullable String identity;

        private Builder() {}

        /**
         * Sets kind.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder kind(final String value) {
            this.kind = value;
            return this;
        }

        /**
         * Sets identity.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder identity(final @Nullable String value) {
            this.identity = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public CredentialHolder build() {
            return new CredentialHolder(Objects.requireNonNull(this.kind, "kind"), this.identity);
        }
    }
}
