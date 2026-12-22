package org.fuin.porelo.contracts.adapter.agent;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * One file an agent's image build fetches from the network.
 *
 * @param url Where to fetch it, an https address.
 * @param sha256 Expected digest; absent only when unverified.
 * @param target Absolute path to install it at.
 * @param mode Octal file mode, for example "0755".
 * @param unverified Whether this artifact is knowingly unverifiable.
 * @param reason Why it is unverifiable, one line; required when unverified.
 * @param license The license the publisher declares for this release: an SPDX id or, where it gives
 *     none, the name it uses.
 * @param owner Who the build step that installs it runs as; absent means "agent".
 */
public record InstallArtifact(
        String url,
        @Nullable String sha256,
        String target,
        String mode,
        @Nullable Boolean unverified,
        @Nullable String reason,
        @Nullable String license,
        @Nullable ArtifactOwner owner)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<InstallArtifact> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String url = members_.required("url", Shapes.TEXT);
                        final String sha256 = members_.optional("sha256", Shapes.TEXT);
                        final String target = members_.required("target", Shapes.TEXT);
                        final String mode = members_.required("mode", Shapes.TEXT);
                        final Boolean unverified = members_.optional("unverified", Shapes.TRUTH);
                        final String reason = members_.optional("reason", Shapes.TEXT);
                        final String license = members_.optional("license", Shapes.TEXT);
                        final ArtifactOwner owner =
                                members_.optional("owner", Shapes.word(ArtifactOwner::of));
                        if (!members_.sound() || url == null || target == null || mode == null) {
                            return null;
                        }
                        return new InstallArtifact(
                                url, sha256, target, mode, unverified, reason, license, owner);
                    });

    /** Refuses a missing member and copies the lists. */
    public InstallArtifact {
        Objects.requireNonNull(url, "url");
        Objects.requireNonNull(target, "target");
        Objects.requireNonNull(mode, "mode");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<InstallArtifact> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("url", this.url);
        if (this.sha256 != null) {
            document.put("sha256", this.sha256);
        }
        document.put("target", this.target);
        document.put("mode", this.mode);
        if (this.unverified != null) {
            document.put("unverified", this.unverified);
        }
        if (this.reason != null) {
            document.put("reason", this.reason);
        }
        if (this.license != null) {
            document.put("license", this.license);
        }
        if (this.owner != null) {
            document.put("owner", this.owner.text());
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
                .url(this.url)
                .sha256(this.sha256)
                .target(this.target)
                .mode(this.mode)
                .unverified(this.unverified)
                .reason(this.reason)
                .license(this.license)
                .owner(this.owner);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "InstallArtifact[url, sha256, target, mode, unverified, reason, license, owner]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String url;
        private @Nullable String sha256;
        private @Nullable String target;
        private @Nullable String mode;
        private @Nullable Boolean unverified;
        private @Nullable String reason;
        private @Nullable String license;
        private @Nullable ArtifactOwner owner;

        private Builder() {}

        /**
         * Sets url.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder url(final String value) {
            this.url = value;
            return this;
        }

        /**
         * Sets sha256.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder sha256(final @Nullable String value) {
            this.sha256 = value;
            return this;
        }

        /**
         * Sets target.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder target(final String value) {
            this.target = value;
            return this;
        }

        /**
         * Sets mode.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder mode(final String value) {
            this.mode = value;
            return this;
        }

        /**
         * Sets unverified.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder unverified(final @Nullable Boolean value) {
            this.unverified = value;
            return this;
        }

        /**
         * Sets reason.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder reason(final @Nullable String value) {
            this.reason = value;
            return this;
        }

        /**
         * Sets license.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder license(final @Nullable String value) {
            this.license = value;
            return this;
        }

        /**
         * Sets owner.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder owner(final @Nullable ArtifactOwner value) {
            this.owner = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public InstallArtifact build() {
            return new InstallArtifact(
                    Objects.requireNonNull(this.url, "url"),
                    this.sha256,
                    Objects.requireNonNull(this.target, "target"),
                    Objects.requireNonNull(this.mode, "mode"),
                    this.unverified,
                    this.reason,
                    this.license,
                    this.owner);
        }
    }
}
