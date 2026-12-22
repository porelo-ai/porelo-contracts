package org.fuin.porelo.contracts.planner;

import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * Where a run works. Exactly one member is present.
 *
 * @param gatePush A push waiting at Porelo's gate, named by its task's name within the project.
 * @param pullRequest A pull request at the forge by its address, such as
 *     https://github.com/owner/repo/pull/12, or http at a machine's own forge: ASCII only, with a
 *     host and without user info, query or fragment; Porelo judges at Start which forge the host
 *     names.
 * @param ownPullRequest The task's own pull request, the one its pushes opened; present only as
 *     true.
 */
public record RunPlace(
        @Nullable GatePush gatePush, @Nullable String pullRequest, @Nullable Boolean ownPullRequest)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<RunPlace> SHAPE =
            Shapes.object(
                    members_ -> {
                        final GatePush gatePush = members_.optional("gatePush", GatePush.SHAPE);
                        final String pullRequest = members_.optional("pullRequest", Shapes.TEXT);
                        final Boolean ownPullRequest =
                                members_.optional("ownPullRequest", Shapes.TRUTH);
                        if (!members_.sound()) {
                            return null;
                        }
                        return new RunPlace(gatePush, pullRequest, ownPullRequest);
                    });

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<RunPlace> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        if (this.gatePush != null) {
            document.put("gatePush", this.gatePush.toDocument());
        }
        if (this.pullRequest != null) {
            document.put("pullRequest", this.pullRequest);
        }
        if (this.ownPullRequest != null) {
            document.put("ownPullRequest", this.ownPullRequest);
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
                .gatePush(this.gatePush)
                .pullRequest(this.pullRequest)
                .ownPullRequest(this.ownPullRequest);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "RunPlace[gatePush, pullRequest, ownPullRequest]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable GatePush gatePush;
        private @Nullable String pullRequest;
        private @Nullable Boolean ownPullRequest;

        private Builder() {}

        /**
         * Sets gatePush.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder gatePush(final @Nullable GatePush value) {
            this.gatePush = value;
            return this;
        }

        /**
         * Sets pullRequest.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder pullRequest(final @Nullable String value) {
            this.pullRequest = value;
            return this;
        }

        /**
         * Sets ownPullRequest.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder ownPullRequest(final @Nullable Boolean value) {
            this.ownPullRequest = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public RunPlace build() {
            return new RunPlace(this.gatePush, this.pullRequest, this.ownPullRequest);
        }
    }
}
