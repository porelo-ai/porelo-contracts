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
 * One thing an agent finds of itself on this machine. Presence only, never a credential's value.
 *
 * @param what What was found.
 * @param path Absolute path it was found at, at most 4096 bytes, with no ".." and no control
 *     character.
 * @param signedIn For a sign-in, its state; absent or not readable means the agent cannot say.
 * @param importable For a sign-in, whether the agent's own extraction can read this route. Porelo
 *     takes over an API key alone, whatever this says: for a subscription the person signs in for
 *     Porelo instead.
 * @param provider For a sign-in, a provider of this agent's definition where known.
 * @param kind For a sign-in, its kind where known.
 */
public record Finding(
        FindingWhat what,
        @Nullable String path,
        @Nullable SignedIn signedIn,
        @Nullable Boolean importable,
        @Nullable String provider,
        @Nullable SignInKind kind)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<Finding> SHAPE =
            Shapes.object(
                    members_ -> {
                        final FindingWhat what =
                                members_.required("what", Shapes.word(FindingWhat::of));
                        final String path = members_.optional("path", Shapes.TEXT);
                        final SignedIn signedIn =
                                members_.readable("signedIn", Shapes.word(SignedIn::of));
                        final Boolean importable = members_.readable("importable", Shapes.TRUTH);
                        final String provider = members_.readable("provider", Shapes.TEXT);
                        final SignInKind kind =
                                members_.readable("kind", Shapes.word(SignInKind::of));
                        if (!members_.sound() || what == null) {
                            return null;
                        }
                        return new Finding(what, path, signedIn, importable, provider, kind);
                    });

    /** Refuses a missing member and copies the lists. */
    public Finding {
        Objects.requireNonNull(what, "what");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<Finding> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("what", this.what.text());
        if (this.path != null) {
            document.put("path", this.path);
        }
        if (this.signedIn != null) {
            document.put("signedIn", this.signedIn.text());
        }
        if (this.importable != null) {
            document.put("importable", this.importable);
        }
        if (this.provider != null) {
            document.put("provider", this.provider);
        }
        if (this.kind != null) {
            document.put("kind", this.kind.text());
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
                .what(this.what)
                .path(this.path)
                .signedIn(this.signedIn)
                .importable(this.importable)
                .provider(this.provider)
                .kind(this.kind);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "Finding[what, path, signedIn, importable, provider, kind]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable FindingWhat what;
        private @Nullable String path;
        private @Nullable SignedIn signedIn;
        private @Nullable Boolean importable;
        private @Nullable String provider;
        private @Nullable SignInKind kind;

        private Builder() {}

        /**
         * Sets what.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder what(final FindingWhat value) {
            this.what = value;
            return this;
        }

        /**
         * Sets path.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder path(final @Nullable String value) {
            this.path = value;
            return this;
        }

        /**
         * Sets signedIn.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder signedIn(final @Nullable SignedIn value) {
            this.signedIn = value;
            return this;
        }

        /**
         * Sets importable.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder importable(final @Nullable Boolean value) {
            this.importable = value;
            return this;
        }

        /**
         * Sets provider.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder provider(final @Nullable String value) {
            this.provider = value;
            return this;
        }

        /**
         * Sets kind.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder kind(final @Nullable SignInKind value) {
            this.kind = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public Finding build() {
            return new Finding(
                    Objects.requireNonNull(this.what, "what"),
                    this.path,
                    this.signedIn,
                    this.importable,
                    this.provider,
                    this.kind);
        }
    }
}
