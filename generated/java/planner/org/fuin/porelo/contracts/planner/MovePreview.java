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
 * What a batch of moves would write, and what a person confirms before it is saved.
 *
 * @param revision The store's revision the answer was read at; opaque to the window, which compares
 *     it only for equality. At most 200 printable characters without spaces, however many
 *     repositories the project has, since the window sends it back as the `Last-Event-ID` header.
 * @param digest A SHA-256 over what a preview showed, as 64 lower-case hexadecimal characters;
 *     opaque to the window, which only sends it back with the save.
 * @param targets Every issue and story the batch changes, each once with the version it stands at:
 *     those it moves and the issues a story's move carries along. The save sends them back in
 *     `seen`.
 * @param issues Every issue the batch moves, each once, in the order the save names them.
 * @param stories Every story the batch moves.
 * @param warnings What the batch can do harm by; empty when it is saved without asking.
 */
public record MovePreview(
        String revision,
        String digest,
        List<Target> targets,
        List<MovedIssue> issues,
        List<MovedStory> stories,
        List<MoveWarning> warnings)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<MovePreview> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String revision = members_.required("revision", Shapes.TEXT);
                        final String digest = members_.required("digest", Shapes.TEXT);
                        final List<Target> targets =
                                members_.required("targets", Shapes.list(Target.SHAPE));
                        final List<MovedIssue> issues =
                                members_.required("issues", Shapes.list(MovedIssue.SHAPE));
                        final List<MovedStory> stories =
                                members_.required("stories", Shapes.list(MovedStory.SHAPE));
                        final List<MoveWarning> warnings =
                                members_.required("warnings", Shapes.list(MoveWarning.SHAPE));
                        if (!members_.sound()
                                || revision == null
                                || digest == null
                                || targets == null
                                || issues == null
                                || stories == null
                                || warnings == null) {
                            return null;
                        }
                        return new MovePreview(
                                revision, digest, targets, issues, stories, warnings);
                    });

    /** Refuses a missing member and copies the lists. */
    public MovePreview {
        Objects.requireNonNull(revision, "revision");
        Objects.requireNonNull(digest, "digest");
        targets = List.copyOf(targets);
        issues = List.copyOf(issues);
        stories = List.copyOf(stories);
        warnings = List.copyOf(warnings);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<MovePreview> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("revision", this.revision);
        document.put("digest", this.digest);
        document.put("targets", Shapes.each(this.targets, each1 -> each1.toDocument()));
        document.put("issues", Shapes.each(this.issues, each1 -> each1.toDocument()));
        document.put("stories", Shapes.each(this.stories, each1 -> each1.toDocument()));
        document.put("warnings", Shapes.each(this.warnings, each1 -> each1.toDocument()));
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
                .revision(this.revision)
                .digest(this.digest)
                .targets(this.targets)
                .issues(this.issues)
                .stories(this.stories)
                .warnings(this.warnings);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "MovePreview[revision, digest, targets, issues, stories, warnings]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String revision;
        private @Nullable String digest;
        private @Nullable List<Target> targets;
        private @Nullable List<MovedIssue> issues;
        private @Nullable List<MovedStory> stories;
        private @Nullable List<MoveWarning> warnings;

        private Builder() {}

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
         * Sets digest.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder digest(final String value) {
            this.digest = value;
            return this;
        }

        /**
         * Sets targets.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder targets(final List<Target> value) {
            this.targets = value;
            return this;
        }

        /**
         * Sets issues.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder issues(final List<MovedIssue> value) {
            this.issues = value;
            return this;
        }

        /**
         * Sets stories.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder stories(final List<MovedStory> value) {
            this.stories = value;
            return this;
        }

        /**
         * Sets warnings.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder warnings(final List<MoveWarning> value) {
            this.warnings = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public MovePreview build() {
            return new MovePreview(
                    Objects.requireNonNull(this.revision, "revision"),
                    Objects.requireNonNull(this.digest, "digest"),
                    Objects.requireNonNull(this.targets, "targets"),
                    Objects.requireNonNull(this.issues, "issues"),
                    Objects.requireNonNull(this.stories, "stories"),
                    Objects.requireNonNull(this.warnings, "warnings"));
        }
    }
}
