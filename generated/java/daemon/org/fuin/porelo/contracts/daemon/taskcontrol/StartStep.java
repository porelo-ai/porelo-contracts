package org.fuin.porelo.contracts.daemon.taskcontrol;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * One step of a start, as the start takes it. The interface shows text, waitingOn and cause, and
 * writes none of its own.
 *
 * @param step Stable name: CHECKOUT, SOURCE, CHECKS, CREDENTIALS, WORKSPACE, CONVERSATION, IMAGE,
 *     CONTAINER, HELPERS or AGENT. A later release may add one; show an unknown one by its text.
 * @param state STARTED, WAITING, DONE or FAILED. An unknown one is shown by its text.
 * @param text One English sentence, such as "Joining the conversation on chat".
 * @param waitingOn What it waits on, such as "the room's homeserver"; "" when it waits on nothing
 *     outside Porelo.
 * @param cause FAILED only: the dependency's last error line, at most 300 characters; "" otherwise.
 * @param container The task's container, on every step once it exists (HELPERS, AGENT); absent
 *     before. A client that stops reading Start at AGENT STARTED follows the task by it: the run
 *     goes on without it.
 * @param directory On CHECKOUT, the source being fetched and added: one STARTED, then one DONE or
 *     FAILED for each. Absent otherwise.
 */
public record StartStep(
        String step,
        String state,
        String text,
        String waitingOn,
        String cause,
        @Nullable String container,
        @Nullable String directory)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<StartStep> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String step = members_.required("step", Shapes.TEXT);
                        final String state = members_.required("state", Shapes.TEXT);
                        final String text = members_.required("text", Shapes.TEXT);
                        final String waitingOn = members_.required("waitingOn", Shapes.TEXT);
                        final String cause = members_.required("cause", Shapes.TEXT);
                        final String container = members_.optional("container", Shapes.TEXT);
                        final String directory = members_.optional("directory", Shapes.TEXT);
                        if (!members_.sound()
                                || step == null
                                || state == null
                                || text == null
                                || waitingOn == null
                                || cause == null) {
                            return null;
                        }
                        return new StartStep(
                                step, state, text, waitingOn, cause, container, directory);
                    });

    /** Refuses a missing member and copies the lists. */
    public StartStep {
        Objects.requireNonNull(step, "step");
        Objects.requireNonNull(state, "state");
        Objects.requireNonNull(text, "text");
        Objects.requireNonNull(waitingOn, "waitingOn");
        Objects.requireNonNull(cause, "cause");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<StartStep> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("step", this.step);
        document.put("state", this.state);
        document.put("text", this.text);
        document.put("waitingOn", this.waitingOn);
        document.put("cause", this.cause);
        if (this.container != null) {
            document.put("container", this.container);
        }
        if (this.directory != null) {
            document.put("directory", this.directory);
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
                .step(this.step)
                .state(this.state)
                .text(this.text)
                .waitingOn(this.waitingOn)
                .cause(this.cause)
                .container(this.container)
                .directory(this.directory);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "StartStep[step, state, text, waitingOn, cause, container, directory]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String step;
        private @Nullable String state;
        private @Nullable String text;
        private @Nullable String waitingOn;
        private @Nullable String cause;
        private @Nullable String container;
        private @Nullable String directory;

        private Builder() {}

        /**
         * Sets step.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder step(final String value) {
            this.step = value;
            return this;
        }

        /**
         * Sets state.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder state(final String value) {
            this.state = value;
            return this;
        }

        /**
         * Sets text.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder text(final String value) {
            this.text = value;
            return this;
        }

        /**
         * Sets waitingOn.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder waitingOn(final String value) {
            this.waitingOn = value;
            return this;
        }

        /**
         * Sets cause.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder cause(final String value) {
            this.cause = value;
            return this;
        }

        /**
         * Sets container.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder container(final @Nullable String value) {
            this.container = value;
            return this;
        }

        /**
         * Sets directory.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder directory(final @Nullable String value) {
            this.directory = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public StartStep build() {
            return new StartStep(
                    Objects.requireNonNull(this.step, "step"),
                    Objects.requireNonNull(this.state, "state"),
                    Objects.requireNonNull(this.text, "text"),
                    Objects.requireNonNull(this.waitingOn, "waitingOn"),
                    Objects.requireNonNull(this.cause, "cause"),
                    this.container,
                    this.directory);
        }
    }
}
