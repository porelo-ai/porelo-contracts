package org.fuin.porelo.contracts.daemon.taskcertificates;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The request of KeyStock.
 *
 * @param project The member project.
 * @param purpose The member purpose.
 * @param count The member count.
 * @param until The member until.
 * @param release What the keys of one KeyStock call are released for, signed into each key's
 *     certificate as its release&#64;porelo extension. work is what is started, in the words the
 *     person read, such as plan "Round 13", at most 300 characters and no control, format or
 *     separator character, or empty; Porelo shows it and never compares it. repositories are the
 *     keys the project file gives the repositories its tasks may work on, compared exactly, none
 *     twice; a repository renamed later is no longer covered. wholeProject lets the released tasks
 *     also read every repository of the project; it never lets a task work on a repository outside
 *     repositories. repositories may be empty only with wholeProject.
 */
public record KeyStockRequest(
        String project, String purpose, long count, String until, StockRelease release)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<KeyStockRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String project = members_.required("project", Shapes.TEXT);
                        final String purpose = members_.required("purpose", Shapes.TEXT);
                        final Long count = members_.required("count", Shapes.WHOLE);
                        final String until = members_.required("until", Shapes.TEXT);
                        final StockRelease release =
                                members_.required("release", StockRelease.SHAPE);
                        if (!members_.sound()
                                || project == null
                                || purpose == null
                                || count == null
                                || until == null
                                || release == null) {
                            return null;
                        }
                        return new KeyStockRequest(project, purpose, count, until, release);
                    });

    /** Refuses a missing member and copies the lists. */
    public KeyStockRequest {
        Objects.requireNonNull(project, "project");
        Objects.requireNonNull(purpose, "purpose");
        Objects.requireNonNull(until, "until");
        Objects.requireNonNull(release, "release");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<KeyStockRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("project", this.project);
        document.put("purpose", this.purpose);
        document.put("count", this.count);
        document.put("until", this.until);
        document.put("release", this.release.toDocument());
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
                .project(this.project)
                .purpose(this.purpose)
                .count(this.count)
                .until(this.until)
                .release(this.release);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "KeyStockRequest[project, purpose, count, until, release]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String project;
        private @Nullable String purpose;
        private @Nullable Long count;
        private @Nullable String until;
        private @Nullable StockRelease release;

        private Builder() {}

        /**
         * Sets project.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder project(final String value) {
            this.project = value;
            return this;
        }

        /**
         * Sets purpose.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder purpose(final String value) {
            this.purpose = value;
            return this;
        }

        /**
         * Sets count.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder count(final long value) {
            this.count = value;
            return this;
        }

        /**
         * Sets until.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder until(final String value) {
            this.until = value;
            return this;
        }

        /**
         * Sets release.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder release(final StockRelease value) {
            this.release = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public KeyStockRequest build() {
            return new KeyStockRequest(
                    Objects.requireNonNull(this.project, "project"),
                    Objects.requireNonNull(this.purpose, "purpose"),
                    Objects.requireNonNull(this.count, "count"),
                    Objects.requireNonNull(this.until, "until"),
                    Objects.requireNonNull(this.release, "release"));
        }
    }
}
