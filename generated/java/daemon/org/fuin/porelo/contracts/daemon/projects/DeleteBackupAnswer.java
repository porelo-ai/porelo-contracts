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
 * The answer of DeleteBackup.
 *
 * @param outcome DELETED, PREVIEWED, NO_SUCH_BACKUP or FAILED.
 * @param fileRemoved Whether the file itself was there to remove. False with DELETED means the
 *     record was cleared for a bundle somebody had already moved - which is a tidy-up, not a loss.
 * @param refs How many pushes it held, from the record. What a person is giving up.
 * @param detail The member detail.
 */
public record DeleteBackupAnswer(String outcome, boolean fileRemoved, long refs, String detail)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<DeleteBackupAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String outcome = members_.required("outcome", Shapes.TEXT);
                        final Boolean fileRemoved = members_.required("fileRemoved", Shapes.TRUTH);
                        final Long refs = members_.required("refs", Shapes.WHOLE);
                        final String detail = members_.required("detail", Shapes.TEXT);
                        if (!members_.sound()
                                || outcome == null
                                || fileRemoved == null
                                || refs == null
                                || detail == null) {
                            return null;
                        }
                        return new DeleteBackupAnswer(outcome, fileRemoved, refs, detail);
                    });

    /** Refuses a missing member and copies the lists. */
    public DeleteBackupAnswer {
        Objects.requireNonNull(outcome, "outcome");
        Objects.requireNonNull(detail, "detail");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<DeleteBackupAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("outcome", this.outcome);
        document.put("fileRemoved", this.fileRemoved);
        document.put("refs", this.refs);
        document.put("detail", this.detail);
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
                .outcome(this.outcome)
                .fileRemoved(this.fileRemoved)
                .refs(this.refs)
                .detail(this.detail);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "DeleteBackupAnswer[outcome, fileRemoved, refs, detail]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String outcome;
        private @Nullable Boolean fileRemoved;
        private @Nullable Long refs;
        private @Nullable String detail;

        private Builder() {}

        /**
         * Sets outcome.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder outcome(final String value) {
            this.outcome = value;
            return this;
        }

        /**
         * Sets fileRemoved.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder fileRemoved(final boolean value) {
            this.fileRemoved = value;
            return this;
        }

        /**
         * Sets refs.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder refs(final long value) {
            this.refs = value;
            return this;
        }

        /**
         * Sets detail.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder detail(final String value) {
            this.detail = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public DeleteBackupAnswer build() {
            return new DeleteBackupAnswer(
                    Objects.requireNonNull(this.outcome, "outcome"),
                    Objects.requireNonNull(this.fileRemoved, "fileRemoved"),
                    Objects.requireNonNull(this.refs, "refs"),
                    Objects.requireNonNull(this.detail, "detail"));
        }
    }
}
