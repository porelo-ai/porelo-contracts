package org.fuin.porelo.contracts.adapter.agent;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * Which requests are observed and read whole, and the rewrites that ask a stream for its usage.
 *
 * @param paths Path suffixes, compared with the request target's path, its query left out; each
 *     starts with "/" or ":", none twice.
 * @param rewrite The rewrites; each names one of paths.
 * @param headers The response headers ReadUsage receives, by name. A name that can carry a
 *     credential or a session is refused.
 */
public record UsageDeclaration(
        List<String> paths, @Nullable List<UsageRewrite> rewrite, @Nullable List<String> headers)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<UsageDeclaration> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<String> paths =
                                members_.required("paths", Shapes.list(Shapes.TEXT));
                        final List<UsageRewrite> rewrite =
                                members_.optional("rewrite", Shapes.list(UsageRewrite.SHAPE));
                        final List<String> headers =
                                members_.optional("headers", Shapes.list(Shapes.TEXT));
                        if (!members_.sound() || paths == null) {
                            return null;
                        }
                        return new UsageDeclaration(paths, rewrite, headers);
                    });

    /** Refuses a missing member and copies the lists. */
    public UsageDeclaration {
        paths = List.copyOf(paths);
        rewrite = rewrite == null ? null : List.copyOf(rewrite);
        headers = headers == null ? null : List.copyOf(headers);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<UsageDeclaration> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("paths", this.paths);
        if (this.rewrite != null) {
            document.put("rewrite", Shapes.each(this.rewrite, each1 -> each1.toDocument()));
        }
        if (this.headers != null) {
            document.put("headers", this.headers);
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
        return new Builder().paths(this.paths).rewrite(this.rewrite).headers(this.headers);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "UsageDeclaration[paths, rewrite, headers]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<String> paths;
        private @Nullable List<UsageRewrite> rewrite;
        private @Nullable List<String> headers;

        private Builder() {}

        /**
         * Sets paths.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder paths(final List<String> value) {
            this.paths = value;
            return this;
        }

        /**
         * Sets rewrite.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder rewrite(final @Nullable List<UsageRewrite> value) {
            this.rewrite = value;
            return this;
        }

        /**
         * Sets headers.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder headers(final @Nullable List<String> value) {
            this.headers = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public UsageDeclaration build() {
            return new UsageDeclaration(
                    Objects.requireNonNull(this.paths, "paths"), this.rewrite, this.headers);
        }
    }
}
