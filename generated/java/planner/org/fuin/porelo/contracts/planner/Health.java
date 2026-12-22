package org.fuin.porelo.contracts.planner;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The record Health.
 *
 * @param status The member status.
 * @param version The planner's package version, as its .deb and .rpm carry it; a snapshot built
 *     locally ends in `+local.` and the minute it was built (UTC, YYYYMMDDHHMM).
 * @param commit The commit the planner was built from; null for a build without a Git checkout.
 * @param poreloAnswers Whether porelod answers the planner now; while it does not, task records,
 *     reports and reviews are unread and no task's call is let through. Always false in the mock
 *     mode.
 * @param log The planner's log file, an absolute path; absent where it keeps none, as in the mock
 *     mode.
 */
public record Health(
        String status,
        String version,
        @Nullable String commit,
        boolean poreloAnswers,
        @Nullable String log)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<Health> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String status = members_.required("status", Shapes.TEXT);
                        final String version = members_.required("version", Shapes.TEXT);
                        final String commit = members_.nullable("commit", Shapes.TEXT);
                        final Boolean poreloAnswers =
                                members_.required("poreloAnswers", Shapes.TRUTH);
                        final String log = members_.optional("log", Shapes.TEXT);
                        if (!members_.sound()
                                || status == null
                                || version == null
                                || poreloAnswers == null) {
                            return null;
                        }
                        return new Health(status, version, commit, poreloAnswers, log);
                    });

    /** Refuses a missing member and copies the lists. */
    public Health {
        Objects.requireNonNull(status, "status");
        Objects.requireNonNull(version, "version");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<Health> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("status", this.status);
        document.put("version", this.version);
        document.put("commit", this.commit);
        document.put("poreloAnswers", this.poreloAnswers);
        if (this.log != null) {
            document.put("log", this.log);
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
                .status(this.status)
                .version(this.version)
                .commit(this.commit)
                .poreloAnswers(this.poreloAnswers)
                .log(this.log);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "Health[status, version, commit, poreloAnswers, log]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String status;
        private @Nullable String version;
        private @Nullable String commit;
        private @Nullable Boolean poreloAnswers;
        private @Nullable String log;

        private Builder() {}

        /**
         * Sets status.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder status(final String value) {
            this.status = value;
            return this;
        }

        /**
         * Sets version.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder version(final String value) {
            this.version = value;
            return this;
        }

        /**
         * Sets commit.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder commit(final @Nullable String value) {
            this.commit = value;
            return this;
        }

        /**
         * Sets poreloAnswers.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder poreloAnswers(final boolean value) {
            this.poreloAnswers = value;
            return this;
        }

        /**
         * Sets log.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder log(final @Nullable String value) {
            this.log = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public Health build() {
            return new Health(
                    Objects.requireNonNull(this.status, "status"),
                    Objects.requireNonNull(this.version, "version"),
                    this.commit,
                    Objects.requireNonNull(this.poreloAnswers, "poreloAnswers"),
                    this.log);
        }
    }
}
