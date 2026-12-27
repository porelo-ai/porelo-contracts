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
 * The pull request a task's own commits are meant for.
 *
 * @param url Its https address.
 * @param owner Who owns the repository its branch is in: for one from a fork, not the owner of
 *     url's. Absent where the forge does not say it.
 * @param branch The branch it comes from. Absent where the forge does not say it.
 */
public record WorkPullRequest(String url, @Nullable String owner, @Nullable String branch)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<WorkPullRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String url = members_.required("url", Shapes.TEXT);
                        final String owner = members_.optional("owner", Shapes.TEXT);
                        final String branch = members_.optional("branch", Shapes.TEXT);
                        if (!members_.sound() || url == null) {
                            return null;
                        }
                        return new WorkPullRequest(url, owner, branch);
                    });

    /** Refuses a missing member and copies the lists. */
    public WorkPullRequest {
        Objects.requireNonNull(url, "url");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<WorkPullRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("url", this.url);
        if (this.owner != null) {
            document.put("owner", this.owner);
        }
        if (this.branch != null) {
            document.put("branch", this.branch);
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
        return new Builder().url(this.url).owner(this.owner).branch(this.branch);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "WorkPullRequest[url, owner, branch]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String url;
        private @Nullable String owner;
        private @Nullable String branch;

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
         * Sets branch.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder branch(final @Nullable String value) {
            this.branch = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public WorkPullRequest build() {
            return new WorkPullRequest(
                    Objects.requireNonNull(this.url, "url"), this.owner, this.branch);
        }
    }
}
