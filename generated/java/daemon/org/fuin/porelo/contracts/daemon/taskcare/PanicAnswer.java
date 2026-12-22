package org.fuin.porelo.contracts.daemon.taskcare;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.fuin.porelo.contracts.daemon.common.StartsHold;
import org.jspecify.annotations.Nullable;

/**
 * The answer of Panic.
 *
 * @param tasks Every task that was running, in the order they were stopped. Empty means nothing was
 *     running.
 * @param surviving Every helper and container that outlived its stop, across all tasks. Non-empty
 *     means somebody has processes to stop by hand, and they are named rather than counted.
 * @param unrecorded Every stopped task whose end could not be written into its work record, each
 *     with why. Non-empty means the stop happened and its record stays open, so the task can come
 *     back as interrupted.
 * @param previewed Whether this only listed what would happen.
 * @param journalled The line written to the account's stop journal, stops.log: when, who, from
 *     where, what stopped and what survived. Empty for a dry run, or when it could not be written -
 *     the stop happened all the same.
 * @param hold The emergency hold that stands after the stop: written before the tasks are listed,
 *     or the one already standing, whose id and since a second stop keeps. It keeps back every
 *     start that runs an agent with nobody attached, whoever makes it, until the person lifts it
 *     (LiftStartsHold); an attended start goes on. On a dry run the one already standing. Absent
 *     when none stands or it could not be written.
 * @param holdFailed Absent when the hold was written (on a dry run: would be); otherwise why it
 *     could not be, in words. The tasks are stopped all the same.
 */
public record PanicAnswer(
        List<PanickedTask> tasks,
        List<String> surviving,
        List<String> unrecorded,
        boolean previewed,
        String journalled,
        @Nullable StartsHold hold,
        @Nullable String holdFailed)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<PanicAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<PanickedTask> tasks =
                                members_.required("tasks", Shapes.list(PanickedTask.SHAPE));
                        final List<String> surviving =
                                members_.required("surviving", Shapes.list(Shapes.TEXT));
                        final List<String> unrecorded =
                                members_.required("unrecorded", Shapes.list(Shapes.TEXT));
                        final Boolean previewed = members_.required("previewed", Shapes.TRUTH);
                        final String journalled = members_.required("journalled", Shapes.TEXT);
                        final StartsHold hold = members_.optional("hold", StartsHold.SHAPE);
                        final String holdFailed = members_.optional("holdFailed", Shapes.TEXT);
                        if (!members_.sound()
                                || tasks == null
                                || surviving == null
                                || unrecorded == null
                                || previewed == null
                                || journalled == null) {
                            return null;
                        }
                        return new PanicAnswer(
                                tasks,
                                surviving,
                                unrecorded,
                                previewed,
                                journalled,
                                hold,
                                holdFailed);
                    });

    /** Refuses a missing member and copies the lists. */
    public PanicAnswer {
        tasks = List.copyOf(tasks);
        surviving = List.copyOf(surviving);
        unrecorded = List.copyOf(unrecorded);
        Objects.requireNonNull(journalled, "journalled");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PanicAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("tasks", Shapes.each(this.tasks, each1 -> each1.toDocument()));
        document.put("surviving", this.surviving);
        document.put("unrecorded", this.unrecorded);
        document.put("previewed", this.previewed);
        document.put("journalled", this.journalled);
        if (this.hold != null) {
            document.put("hold", this.hold.toDocument());
        }
        if (this.holdFailed != null) {
            document.put("holdFailed", this.holdFailed);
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
                .tasks(this.tasks)
                .surviving(this.surviving)
                .unrecorded(this.unrecorded)
                .previewed(this.previewed)
                .journalled(this.journalled)
                .hold(this.hold)
                .holdFailed(this.holdFailed);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PanicAnswer[tasks, surviving, unrecorded, previewed, journalled, hold, holdFailed]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<PanickedTask> tasks;
        private @Nullable List<String> surviving;
        private @Nullable List<String> unrecorded;
        private @Nullable Boolean previewed;
        private @Nullable String journalled;
        private @Nullable StartsHold hold;
        private @Nullable String holdFailed;

        private Builder() {}

        /**
         * Sets tasks.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder tasks(final List<PanickedTask> value) {
            this.tasks = value;
            return this;
        }

        /**
         * Sets surviving.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder surviving(final List<String> value) {
            this.surviving = value;
            return this;
        }

        /**
         * Sets unrecorded.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder unrecorded(final List<String> value) {
            this.unrecorded = value;
            return this;
        }

        /**
         * Sets previewed.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder previewed(final boolean value) {
            this.previewed = value;
            return this;
        }

        /**
         * Sets journalled.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder journalled(final String value) {
            this.journalled = value;
            return this;
        }

        /**
         * Sets hold.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder hold(final @Nullable StartsHold value) {
            this.hold = value;
            return this;
        }

        /**
         * Sets holdFailed.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder holdFailed(final @Nullable String value) {
            this.holdFailed = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PanicAnswer build() {
            return new PanicAnswer(
                    Objects.requireNonNull(this.tasks, "tasks"),
                    Objects.requireNonNull(this.surviving, "surviving"),
                    Objects.requireNonNull(this.unrecorded, "unrecorded"),
                    Objects.requireNonNull(this.previewed, "previewed"),
                    Objects.requireNonNull(this.journalled, "journalled"),
                    this.hold,
                    this.holdFailed);
        }
    }
}
