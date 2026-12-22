package org.fuin.porelo.contracts.daemon.projects;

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
 * The answer of RestoreBackup.
 *
 * @param outcome RESTORED, PREVIEWED, HOLDS_WORK, NO_SUCH_PROJECT, NO_SUCH_BACKUP or FAILED.
 * @param mirror The mirror that would be written, or was.
 * @param unreviewed Refs nobody reviewed. Non-empty with HOLDS_WORK, and also under force - it is
 *     what force destroys, so it is worth showing afterwards as well as before.
 * @param detail The member detail.
 */
public record RestoreBackupAnswer(
        String outcome, String mirror, List<String> unreviewed, String detail)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<RestoreBackupAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String outcome = members_.required("outcome", Shapes.TEXT);
                        final String mirror = members_.required("mirror", Shapes.TEXT);
                        final List<String> unreviewed =
                                members_.required("unreviewed", Shapes.list(Shapes.TEXT));
                        final String detail = members_.required("detail", Shapes.TEXT);
                        if (!members_.sound()
                                || outcome == null
                                || mirror == null
                                || unreviewed == null
                                || detail == null) {
                            return null;
                        }
                        return new RestoreBackupAnswer(outcome, mirror, unreviewed, detail);
                    });

    /** Refuses a missing member and copies the lists. */
    public RestoreBackupAnswer {
        Objects.requireNonNull(outcome, "outcome");
        Objects.requireNonNull(mirror, "mirror");
        unreviewed = List.copyOf(unreviewed);
        Objects.requireNonNull(detail, "detail");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<RestoreBackupAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("outcome", this.outcome);
        document.put("mirror", this.mirror);
        document.put("unreviewed", this.unreviewed);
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
                .mirror(this.mirror)
                .unreviewed(this.unreviewed)
                .detail(this.detail);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "RestoreBackupAnswer[outcome, mirror, unreviewed, detail]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String outcome;
        private @Nullable String mirror;
        private @Nullable List<String> unreviewed;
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
         * Sets mirror.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder mirror(final String value) {
            this.mirror = value;
            return this;
        }

        /**
         * Sets unreviewed.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder unreviewed(final List<String> value) {
            this.unreviewed = value;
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
        public RestoreBackupAnswer build() {
            return new RestoreBackupAnswer(
                    Objects.requireNonNull(this.outcome, "outcome"),
                    Objects.requireNonNull(this.mirror, "mirror"),
                    Objects.requireNonNull(this.unreviewed, "unreviewed"),
                    Objects.requireNonNull(this.detail, "detail"));
        }
    }
}
