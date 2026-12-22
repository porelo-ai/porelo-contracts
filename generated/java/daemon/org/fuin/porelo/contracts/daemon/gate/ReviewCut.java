package org.fuin.porelo.contracts.daemon.gate;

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
 * Where a Review's diff was cut to fit one message.
 *
 * @param shownFiles Files whose patch is in diff, and files whose patch is not.
 * @param omittedFiles The member omittedFiles.
 * @param omitted The omitted files' paths, in the diff's order: each is in Review.files with its
 *     rank.
 * @param command The command that prints the whole review, patch included, on the daemon's machine.
 */
public record ReviewCut(
        long shownFiles, long omittedFiles, List<String> omitted, List<String> command)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<ReviewCut> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Long shownFiles = members_.required("shownFiles", Shapes.WHOLE);
                        final Long omittedFiles = members_.required("omittedFiles", Shapes.WHOLE);
                        final List<String> omitted =
                                members_.required("omitted", Shapes.list(Shapes.TEXT));
                        final List<String> command =
                                members_.required("command", Shapes.list(Shapes.TEXT));
                        if (!members_.sound()
                                || shownFiles == null
                                || omittedFiles == null
                                || omitted == null
                                || command == null) {
                            return null;
                        }
                        return new ReviewCut(shownFiles, omittedFiles, omitted, command);
                    });

    /** Refuses a missing member and copies the lists. */
    public ReviewCut {
        omitted = List.copyOf(omitted);
        command = List.copyOf(command);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ReviewCut> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("shownFiles", this.shownFiles);
        document.put("omittedFiles", this.omittedFiles);
        document.put("omitted", this.omitted);
        document.put("command", this.command);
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
                .shownFiles(this.shownFiles)
                .omittedFiles(this.omittedFiles)
                .omitted(this.omitted)
                .command(this.command);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ReviewCut[shownFiles, omittedFiles, omitted, command]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable Long shownFiles;
        private @Nullable Long omittedFiles;
        private @Nullable List<String> omitted;
        private @Nullable List<String> command;

        private Builder() {}

        /**
         * Sets shownFiles.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder shownFiles(final long value) {
            this.shownFiles = value;
            return this;
        }

        /**
         * Sets omittedFiles.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder omittedFiles(final long value) {
            this.omittedFiles = value;
            return this;
        }

        /**
         * Sets omitted.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder omitted(final List<String> value) {
            this.omitted = value;
            return this;
        }

        /**
         * Sets command.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder command(final List<String> value) {
            this.command = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ReviewCut build() {
            return new ReviewCut(
                    Objects.requireNonNull(this.shownFiles, "shownFiles"),
                    Objects.requireNonNull(this.omittedFiles, "omittedFiles"),
                    Objects.requireNonNull(this.omitted, "omitted"),
                    Objects.requireNonNull(this.command, "command"));
        }
    }
}
