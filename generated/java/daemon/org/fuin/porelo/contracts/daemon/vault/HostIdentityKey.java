package org.fuin.porelo.contracts.daemon.vault;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * One key: an OpenSSH public key line, 'ssh-ed25519 AAAA... comment', and its private half.
 *
 * @param public_ The member public.
 * @param private_ One unencrypted OpenSSH private key whose public half is public. Absent in
 *     HostIdentityPublic.
 */
public record HostIdentityKey(String public_, @Nullable String private_) implements WireRecord {

    /** How it is read. */
    public static final Shape<HostIdentityKey> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String public_ = members_.required("public", Shapes.TEXT);
                        final String private_ = members_.optional("private", Shapes.TEXT);
                        if (!members_.sound() || public_ == null) {
                            return null;
                        }
                        return new HostIdentityKey(public_, private_);
                    });

    /** Refuses a missing member and copies the lists. */
    public HostIdentityKey {
        Objects.requireNonNull(public_, "public");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<HostIdentityKey> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("public", this.public_);
        if (this.private_ != null) {
            document.put("private", this.private_);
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
        return new Builder().public_(this.public_).private_(this.private_);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "HostIdentityKey[public_, private_]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String public_;
        private @Nullable String private_;

        private Builder() {}

        /**
         * Sets public_.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder public_(final String value) {
            this.public_ = value;
            return this;
        }

        /**
         * Sets private_.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder private_(final @Nullable String value) {
            this.private_ = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public HostIdentityKey build() {
            return new HostIdentityKey(
                    Objects.requireNonNull(this.public_, "public"), this.private_);
        }
    }
}
