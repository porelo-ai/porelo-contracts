package org.fuin.porelo.contracts.daemon.gate;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * One file a pending push changes, as a person should meet it in a review.
 *
 * <p>Ranked by consequence, not by suspicion: nothing here detects anything. DANGEROUS is a fixed
 * list of kinds Porelo ships - a CI definition, a build script, a dependency manifest or lockfile,
 * something that runs on checkout or when the repository is opened, a file made executable, a
 * symbolic link - and is named however small the change. GENERATED and REFORMATTING are what is
 * almost never the finding; they are moved to the end, never hidden, and a dangerous file is never
 * either.
 *
 * @param path Its path in the repository, after the change. A rename is a removal and an addition.
 * @param status A, M, D or T, as git reports it.
 * @param added Lines added and removed; -1 for a binary file.
 * @param removed The member removed.
 * @param addedIgnoringLineEndings Counts over the same range, with git's --ignore-space-at-eol; -1
 *     for binary files. Absent from older daemons. This also ignores trailing spaces, not only CRLF
 *     changes.
 * @param removedIgnoringLineEndings The member removedIgnoringLineEndings.
 * @param rank DANGEROUS, ORDINARY, GENERATED or REFORMATTING - the order to read them in.
 * @param reason Why it has that rank, in words; "" for an ORDINARY file.
 * @param origin The delivery this file came in through: its content at the push is exactly a file
 *     Porelo handed into the task, at any path. Absent for the agent's own work, and from older
 *     daemons.
 */
public record ReviewFile(
        String path,
        String status,
        long added,
        long removed,
        @Nullable Long addedIgnoringLineEndings,
        @Nullable Long removedIgnoringLineEndings,
        String rank,
        String reason,
        @Nullable DeliveredOrigin origin)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<ReviewFile> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String path = members_.required("path", Shapes.TEXT);
                        final String status = members_.required("status", Shapes.TEXT);
                        final Long added = members_.required("added", Shapes.WHOLE);
                        final Long removed = members_.required("removed", Shapes.WHOLE);
                        final Long addedIgnoringLineEndings =
                                members_.optional("addedIgnoringLineEndings", Shapes.WHOLE);
                        final Long removedIgnoringLineEndings =
                                members_.optional("removedIgnoringLineEndings", Shapes.WHOLE);
                        final String rank = members_.required("rank", Shapes.TEXT);
                        final String reason = members_.required("reason", Shapes.TEXT);
                        final DeliveredOrigin origin =
                                members_.optional("origin", DeliveredOrigin.SHAPE);
                        if (!members_.sound()
                                || path == null
                                || status == null
                                || added == null
                                || removed == null
                                || rank == null
                                || reason == null) {
                            return null;
                        }
                        return new ReviewFile(
                                path,
                                status,
                                added,
                                removed,
                                addedIgnoringLineEndings,
                                removedIgnoringLineEndings,
                                rank,
                                reason,
                                origin);
                    });

    /** Refuses a missing member and copies the lists. */
    public ReviewFile {
        Objects.requireNonNull(path, "path");
        Objects.requireNonNull(status, "status");
        Objects.requireNonNull(rank, "rank");
        Objects.requireNonNull(reason, "reason");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ReviewFile> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("path", this.path);
        document.put("status", this.status);
        document.put("added", this.added);
        document.put("removed", this.removed);
        if (this.addedIgnoringLineEndings != null) {
            document.put("addedIgnoringLineEndings", this.addedIgnoringLineEndings);
        }
        if (this.removedIgnoringLineEndings != null) {
            document.put("removedIgnoringLineEndings", this.removedIgnoringLineEndings);
        }
        document.put("rank", this.rank);
        document.put("reason", this.reason);
        if (this.origin != null) {
            document.put("origin", this.origin.toDocument());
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
                .path(this.path)
                .status(this.status)
                .added(this.added)
                .removed(this.removed)
                .addedIgnoringLineEndings(this.addedIgnoringLineEndings)
                .removedIgnoringLineEndings(this.removedIgnoringLineEndings)
                .rank(this.rank)
                .reason(this.reason)
                .origin(this.origin);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ReviewFile[path, status, added, removed, addedIgnoringLineEndings,"
                   + " removedIgnoringLineEndings, rank, reason, origin]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String path;
        private @Nullable String status;
        private @Nullable Long added;
        private @Nullable Long removed;
        private @Nullable Long addedIgnoringLineEndings;
        private @Nullable Long removedIgnoringLineEndings;
        private @Nullable String rank;
        private @Nullable String reason;
        private @Nullable DeliveredOrigin origin;

        private Builder() {}

        /**
         * Sets path.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder path(final String value) {
            this.path = value;
            return this;
        }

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
         * Sets added.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder added(final long value) {
            this.added = value;
            return this;
        }

        /**
         * Sets removed.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder removed(final long value) {
            this.removed = value;
            return this;
        }

        /**
         * Sets addedIgnoringLineEndings.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder addedIgnoringLineEndings(final @Nullable Long value) {
            this.addedIgnoringLineEndings = value;
            return this;
        }

        /**
         * Sets removedIgnoringLineEndings.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder removedIgnoringLineEndings(final @Nullable Long value) {
            this.removedIgnoringLineEndings = value;
            return this;
        }

        /**
         * Sets rank.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder rank(final String value) {
            this.rank = value;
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
         * Sets origin.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder origin(final @Nullable DeliveredOrigin value) {
            this.origin = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ReviewFile build() {
            return new ReviewFile(
                    Objects.requireNonNull(this.path, "path"),
                    Objects.requireNonNull(this.status, "status"),
                    Objects.requireNonNull(this.added, "added"),
                    Objects.requireNonNull(this.removed, "removed"),
                    this.addedIgnoringLineEndings,
                    this.removedIgnoringLineEndings,
                    Objects.requireNonNull(this.rank, "rank"),
                    Objects.requireNonNull(this.reason, "reason"),
                    this.origin);
        }
    }
}
