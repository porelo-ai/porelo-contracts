package org.fuin.porelo.contracts.daemon.taskcare;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The answer of Prepare. Streamed, each answer before the last holds 'line' alone; the last holds
 * all but 'line'.
 *
 * @param line One line of progress, in a stream's answers before the last.
 * @param outcome PREPARED, PREVIEWED, NO_SUCH_PROJECT or FAILED.
 * @param image The image name, or "" when nothing was built.
 * @param rebuild The depth actually used, so an unrecognised one is visible rather than silently
 *     defaulted.
 * @param output Progress, when no stream was asked for. Empty when it was streamed.
 * @param detail Why it failed, naming the step. "" otherwise.
 */
public record PrepareAnswer(
        @Nullable String line,
        @Nullable String outcome,
        @Nullable String image,
        @Nullable String rebuild,
        @Nullable List<String> output,
        @Nullable String detail)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<PrepareAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String line = members_.optional("line", Shapes.TEXT);
                        final String outcome = members_.optional("outcome", Shapes.TEXT);
                        final String image = members_.optional("image", Shapes.TEXT);
                        final String rebuild = members_.optional("rebuild", Shapes.TEXT);
                        final List<String> output =
                                members_.optional("output", Shapes.list(Shapes.TEXT));
                        final String detail = members_.optional("detail", Shapes.TEXT);
                        if (!members_.sound()) {
                            return null;
                        }
                        return new PrepareAnswer(line, outcome, image, rebuild, output, detail);
                    });

    /** Refuses a missing member and copies the lists. */
    public PrepareAnswer {
        output = output == null ? null : List.copyOf(output);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PrepareAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        if (this.line != null) {
            document.put("line", this.line);
        }
        if (this.outcome != null) {
            document.put("outcome", this.outcome);
        }
        if (this.image != null) {
            document.put("image", this.image);
        }
        if (this.rebuild != null) {
            document.put("rebuild", this.rebuild);
        }
        if (this.output != null) {
            document.put("output", this.output);
        }
        if (this.detail != null) {
            document.put("detail", this.detail);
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
                .line(this.line)
                .outcome(this.outcome)
                .image(this.image)
                .rebuild(this.rebuild)
                .output(this.output)
                .detail(this.detail);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PrepareAnswer[line, outcome, image, rebuild, output, detail]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String line;
        private @Nullable String outcome;
        private @Nullable String image;
        private @Nullable String rebuild;
        private @Nullable List<String> output;
        private @Nullable String detail;

        private Builder() {}

        /**
         * Sets line.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder line(final @Nullable String value) {
            this.line = value;
            return this;
        }

        /**
         * Sets outcome.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder outcome(final @Nullable String value) {
            this.outcome = value;
            return this;
        }

        /**
         * Sets image.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder image(final @Nullable String value) {
            this.image = value;
            return this;
        }

        /**
         * Sets rebuild.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder rebuild(final @Nullable String value) {
            this.rebuild = value;
            return this;
        }

        /**
         * Sets output.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder output(final @Nullable List<String> value) {
            this.output = value;
            return this;
        }

        /**
         * Sets detail.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder detail(final @Nullable String value) {
            this.detail = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PrepareAnswer build() {
            return new PrepareAnswer(
                    this.line, this.outcome, this.image, this.rebuild, this.output, this.detail);
        }
    }
}
