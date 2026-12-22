package org.fuin.porelo.contracts.planner;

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
 * What the runs of a project are or changed, as the event `work` of the stream carries it, read
 * with the board at `revision` or, for a change of a run or the rules alone, with the board told
 * last. Frame 0 is whole: it replaces all work held, a story or issue it leaves out has none, and
 * an absent `plan` means that none runs. The first on each connection is frame 0, and so is one
 * that no change can express: one with `unavailable`, the first after it, and one whose running
 * plan went away. Each other frame follows the one before by one and tells what changed: `stories`
 * and `issues` replace the work of each id they name, the removed lists name those that have none
 * any more, and an absent member left the work held as it was; a frame with none of them moves only
 * `revision`. `rules` is told in each frame 0 and when it changed, also with `unavailable`. A frame
 * that does not follow the one held is not applied: reconnect instead. A frame with `unavailable`
 * tells that the work record cannot be read: all work and the running plan are unknown, never none,
 * until the next frame 0 without it.
 *
 * @param frame The member frame.
 * @param revision The revision of the board the work was read with.
 * @param generation The work record's generation the work was read at; absent with `unavailable`. A
 *     generation that moved while nothing here changed sends no frame.
 * @param unavailable Why the work record cannot be read; absent while it can.
 * @param stories Each story whose recorded run is new or changed, by story; in frame 0 each with
 *     one.
 * @param removedStories The stories that have no recorded run any more.
 * @param issues Each issue whose work is new or changed, by issue; in frame 0 each with any.
 * @param removedIssues The issues that have no work any more.
 * @param plan The id of the project's newest running plan, in frame 0 and when another one runs.
 * @param installation This computer's installation, in frame 0 and when it changed.
 * @param rules A digest of the work rules as read, in frame 0 and when it changed; `getWorkRules`
 *     is read anew only when it differs from the one held. Absent in frame 0 when the rules could
 *     not be read.
 */
public record WorkFrame(
        long frame,
        String revision,
        @Nullable Long generation,
        @Nullable String unavailable,
        @Nullable List<StoryWork> stories,
        @Nullable List<String> removedStories,
        @Nullable List<IssueWork> issues,
        @Nullable List<String> removedIssues,
        @Nullable String plan,
        @Nullable Installation installation,
        @Nullable String rules)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<WorkFrame> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Long frame = members_.required("frame", Shapes.WHOLE);
                        final String revision = members_.required("revision", Shapes.TEXT);
                        final Long generation = members_.optional("generation", Shapes.WHOLE);
                        final String unavailable = members_.optional("unavailable", Shapes.TEXT);
                        final List<StoryWork> stories =
                                members_.optional("stories", Shapes.list(StoryWork.SHAPE));
                        final List<String> removedStories =
                                members_.optional("removedStories", Shapes.list(Shapes.TEXT));
                        final List<IssueWork> issues =
                                members_.optional("issues", Shapes.list(IssueWork.SHAPE));
                        final List<String> removedIssues =
                                members_.optional("removedIssues", Shapes.list(Shapes.TEXT));
                        final String plan = members_.optional("plan", Shapes.TEXT);
                        final Installation installation =
                                members_.optional("installation", Installation.SHAPE);
                        final String rules = members_.optional("rules", Shapes.TEXT);
                        if (!members_.sound() || frame == null || revision == null) {
                            return null;
                        }
                        return new WorkFrame(
                                frame,
                                revision,
                                generation,
                                unavailable,
                                stories,
                                removedStories,
                                issues,
                                removedIssues,
                                plan,
                                installation,
                                rules);
                    });

    /** Refuses a missing member and copies the lists. */
    public WorkFrame {
        Objects.requireNonNull(revision, "revision");
        stories = stories == null ? null : List.copyOf(stories);
        removedStories = removedStories == null ? null : List.copyOf(removedStories);
        issues = issues == null ? null : List.copyOf(issues);
        removedIssues = removedIssues == null ? null : List.copyOf(removedIssues);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<WorkFrame> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("frame", this.frame);
        document.put("revision", this.revision);
        if (this.generation != null) {
            document.put("generation", this.generation);
        }
        if (this.unavailable != null) {
            document.put("unavailable", this.unavailable);
        }
        if (this.stories != null) {
            document.put("stories", Shapes.each(this.stories, each1 -> each1.toDocument()));
        }
        if (this.removedStories != null) {
            document.put("removedStories", this.removedStories);
        }
        if (this.issues != null) {
            document.put("issues", Shapes.each(this.issues, each1 -> each1.toDocument()));
        }
        if (this.removedIssues != null) {
            document.put("removedIssues", this.removedIssues);
        }
        if (this.plan != null) {
            document.put("plan", this.plan);
        }
        if (this.installation != null) {
            document.put("installation", this.installation.toDocument());
        }
        if (this.rules != null) {
            document.put("rules", this.rules);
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
                .frame(this.frame)
                .revision(this.revision)
                .generation(this.generation)
                .unavailable(this.unavailable)
                .stories(this.stories)
                .removedStories(this.removedStories)
                .issues(this.issues)
                .removedIssues(this.removedIssues)
                .plan(this.plan)
                .installation(this.installation)
                .rules(this.rules);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "WorkFrame[frame, revision, generation, unavailable, stories, removedStories,"
                   + " issues, removedIssues, plan, installation, rules]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable Long frame;
        private @Nullable String revision;
        private @Nullable Long generation;
        private @Nullable String unavailable;
        private @Nullable List<StoryWork> stories;
        private @Nullable List<String> removedStories;
        private @Nullable List<IssueWork> issues;
        private @Nullable List<String> removedIssues;
        private @Nullable String plan;
        private @Nullable Installation installation;
        private @Nullable String rules;

        private Builder() {}

        /**
         * Sets frame.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder frame(final long value) {
            this.frame = value;
            return this;
        }

        /**
         * Sets revision.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder revision(final String value) {
            this.revision = value;
            return this;
        }

        /**
         * Sets generation.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder generation(final @Nullable Long value) {
            this.generation = value;
            return this;
        }

        /**
         * Sets unavailable.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder unavailable(final @Nullable String value) {
            this.unavailable = value;
            return this;
        }

        /**
         * Sets stories.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder stories(final @Nullable List<StoryWork> value) {
            this.stories = value;
            return this;
        }

        /**
         * Sets removedStories.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder removedStories(final @Nullable List<String> value) {
            this.removedStories = value;
            return this;
        }

        /**
         * Sets issues.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder issues(final @Nullable List<IssueWork> value) {
            this.issues = value;
            return this;
        }

        /**
         * Sets removedIssues.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder removedIssues(final @Nullable List<String> value) {
            this.removedIssues = value;
            return this;
        }

        /**
         * Sets plan.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder plan(final @Nullable String value) {
            this.plan = value;
            return this;
        }

        /**
         * Sets installation.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder installation(final @Nullable Installation value) {
            this.installation = value;
            return this;
        }

        /**
         * Sets rules.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder rules(final @Nullable String value) {
            this.rules = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public WorkFrame build() {
            return new WorkFrame(
                    Objects.requireNonNull(this.frame, "frame"),
                    Objects.requireNonNull(this.revision, "revision"),
                    this.generation,
                    this.unavailable,
                    this.stories,
                    this.removedStories,
                    this.issues,
                    this.removedIssues,
                    this.plan,
                    this.installation,
                    this.rules);
        }
    }
}
