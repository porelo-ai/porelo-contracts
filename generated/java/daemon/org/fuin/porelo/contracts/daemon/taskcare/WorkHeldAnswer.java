package org.fuin.porelo.contracts.daemon.taskcare;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The answer of WorkHeld.
 *
 * @param readable Whether what it holds could be established at all.
 * @param changedFiles Files changed and not committed.
 * @param unpushedCommits Commits on no remote.
 * @param asOf When this was true, ISO-8601. Absent while the task runs.
 */
public record WorkHeldAnswer(
        boolean readable, long changedFiles, long unpushedCommits, @Nullable String asOf)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<WorkHeldAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Boolean readable = members_.required("readable", Shapes.TRUTH);
                        final Long changedFiles = members_.required("changedFiles", Shapes.WHOLE);
                        final Long unpushedCommits =
                                members_.required("unpushedCommits", Shapes.WHOLE);
                        final String asOf = members_.optional("asOf", Shapes.TEXT);
                        if (!members_.sound()
                                || readable == null
                                || changedFiles == null
                                || unpushedCommits == null) {
                            return null;
                        }
                        return new WorkHeldAnswer(readable, changedFiles, unpushedCommits, asOf);
                    });

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<WorkHeldAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("readable", this.readable);
        document.put("changedFiles", this.changedFiles);
        document.put("unpushedCommits", this.unpushedCommits);
        if (this.asOf != null) {
            document.put("asOf", this.asOf);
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
                .readable(this.readable)
                .changedFiles(this.changedFiles)
                .unpushedCommits(this.unpushedCommits)
                .asOf(this.asOf);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "WorkHeldAnswer[readable, changedFiles, unpushedCommits, asOf]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable Boolean readable;
        private @Nullable Long changedFiles;
        private @Nullable Long unpushedCommits;
        private @Nullable String asOf;

        private Builder() {}

        /**
         * Sets readable.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder readable(final boolean value) {
            this.readable = value;
            return this;
        }

        /**
         * Sets changedFiles.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder changedFiles(final long value) {
            this.changedFiles = value;
            return this;
        }

        /**
         * Sets unpushedCommits.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder unpushedCommits(final long value) {
            this.unpushedCommits = value;
            return this;
        }

        /**
         * Sets asOf.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder asOf(final @Nullable String value) {
            this.asOf = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public WorkHeldAnswer build() {
            return new WorkHeldAnswer(
                    Objects.requireNonNull(this.readable, "readable"),
                    Objects.requireNonNull(this.changedFiles, "changedFiles"),
                    Objects.requireNonNull(this.unpushedCommits, "unpushedCommits"),
                    this.asOf);
        }
    }
}
