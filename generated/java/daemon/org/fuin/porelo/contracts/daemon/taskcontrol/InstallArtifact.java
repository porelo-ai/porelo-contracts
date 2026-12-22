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
 * One file an agent fetches while its image is built.
 *
 * @param url Where it is fetched from.
 * @param sha256 Expected SHA-256, or "" when there is none - in which case 'unverified' says
 *     whether that is deliberate.
 * @param target Absolute path it is installed at.
 * @param unverified Whether it is knowingly unverifiable. An artifact with no digest and no reason
 *     is a mistake; one with a reason is a decision somebody made and can be shown as such.
 * @param reason Why it cannot be verified. "" unless 'unverified'.
 * @param owner Who installs it: "root", before the agent's root steps, or "agent", as the agent's
 *     user. Absent, from a daemon older than the field, means "agent".
 */
public record InstallArtifact(
        String url,
        String sha256,
        String target,
        boolean unverified,
        String reason,
        @Nullable String owner)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<InstallArtifact> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String url = members_.required("url", Shapes.TEXT);
                        final String sha256 = members_.required("sha256", Shapes.TEXT);
                        final String target = members_.required("target", Shapes.TEXT);
                        final Boolean unverified = members_.required("unverified", Shapes.TRUTH);
                        final String reason = members_.required("reason", Shapes.TEXT);
                        final String owner = members_.optional("owner", Shapes.TEXT);
                        if (!members_.sound()
                                || url == null
                                || sha256 == null
                                || target == null
                                || unverified == null
                                || reason == null) {
                            return null;
                        }
                        return new InstallArtifact(url, sha256, target, unverified, reason, owner);
                    });

    /** Refuses a missing member and copies the lists. */
    public InstallArtifact {
        Objects.requireNonNull(url, "url");
        Objects.requireNonNull(sha256, "sha256");
        Objects.requireNonNull(target, "target");
        Objects.requireNonNull(reason, "reason");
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
        document.put("sha256", this.sha256);
        document.put("target", this.target);
        document.put("unverified", this.unverified);
        document.put("reason", this.reason);
        if (this.owner != null) {
            document.put("owner", this.owner);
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
                .unverified(this.unverified)
                .reason(this.reason)
                .owner(this.owner);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "InstallArtifact[url, sha256, target, unverified, reason, owner]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String url;
        private @Nullable String sha256;
        private @Nullable String target;
        private @Nullable Boolean unverified;
        private @Nullable String reason;
        private @Nullable String owner;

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
         * @param value The value.
         * @return This builder.
         */
        public Builder sha256(final String value) {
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
         * Sets unverified.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder unverified(final boolean value) {
            this.unverified = value;
            return this;
        }

        /**
         * Sets reason.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder reason(final String value) {
            this.reason = value;
            return this;
        }

        /**
         * Sets owner.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder owner(final @Nullable String value) {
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
                    Objects.requireNonNull(this.sha256, "sha256"),
                    Objects.requireNonNull(this.target, "target"),
                    Objects.requireNonNull(this.unverified, "unverified"),
                    Objects.requireNonNull(this.reason, "reason"),
                    this.owner);
        }
    }
}
