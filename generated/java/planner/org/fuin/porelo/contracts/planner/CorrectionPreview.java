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
 * What a correction would write, and the digest its save sends back.
 *
 * @param revision The store's revision the answer was read at; opaque to the window, which compares
 *     it only for equality. At most 200 printable characters without spaces, however many
 *     repositories the project has, since the window sends it back as the `Last-Event-ID` header.
 * @param digest A SHA-256 over what a preview showed, as 64 lower-case hexadecimal characters;
 *     opaque to the window, which only sends it back with the save.
 * @param targets Every item the correction changes, each once with the version it stands at. The
 *     save sends them back in `seen`. Empty for a Labels, which changes no item.
 * @param story The story it writes, or null.
 * @param issue The issue it writes, or null.
 * @param repository The repository whose labels it writes, or null.
 * @param warning The kind of the warning it sets right.
 * @param from What the item holds now of what the correction changes, empty when none is told; a
 *     Priority's warning tells none, so it is empty for one, and so is a Labels', whose calls say
 *     what changes.
 * @param to What it is written with, the choice picked; empty for a Labels, which its calls say.
 * @param calls For a Labels, every call it makes on the repository's forge, in the order it makes
 *     them: each default label deleted, then each missing topic label created, then each differing
 *     one updated, each in its list's order; the repository's own labels are never named. Empty for
 *     every other kind.
 */
public record CorrectionPreview(
        String revision,
        String digest,
        List<Target> targets,
        @Nullable String story,
        @Nullable String issue,
        @Nullable String repository,
        String warning,
        String from,
        String to,
        List<LabelCall> calls)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<CorrectionPreview> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String revision = members_.required("revision", Shapes.TEXT);
                        final String digest = members_.required("digest", Shapes.TEXT);
                        final List<Target> targets =
                                members_.required("targets", Shapes.list(Target.SHAPE));
                        final String story = members_.nullable("story", Shapes.TEXT);
                        final String issue = members_.nullable("issue", Shapes.TEXT);
                        final String repository = members_.nullable("repository", Shapes.TEXT);
                        final String warning = members_.required("warning", Shapes.TEXT);
                        final String from = members_.required("from", Shapes.TEXT);
                        final String to = members_.required("to", Shapes.TEXT);
                        final List<LabelCall> calls =
                                members_.required("calls", Shapes.list(LabelCall.SHAPE));
                        if (!members_.sound()
                                || revision == null
                                || digest == null
                                || targets == null
                                || warning == null
                                || from == null
                                || to == null
                                || calls == null) {
                            return null;
                        }
                        return new CorrectionPreview(
                                revision,
                                digest,
                                targets,
                                story,
                                issue,
                                repository,
                                warning,
                                from,
                                to,
                                calls);
                    });

    /** Refuses a missing member and copies the lists. */
    public CorrectionPreview {
        Objects.requireNonNull(revision, "revision");
        Objects.requireNonNull(digest, "digest");
        targets = List.copyOf(targets);
        Objects.requireNonNull(warning, "warning");
        Objects.requireNonNull(from, "from");
        Objects.requireNonNull(to, "to");
        calls = List.copyOf(calls);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<CorrectionPreview> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("revision", this.revision);
        document.put("digest", this.digest);
        document.put("targets", Shapes.each(this.targets, each1 -> each1.toDocument()));
        document.put("story", this.story);
        document.put("issue", this.issue);
        document.put("repository", this.repository);
        document.put("warning", this.warning);
        document.put("from", this.from);
        document.put("to", this.to);
        document.put("calls", Shapes.each(this.calls, each1 -> each1.toDocument()));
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
                .story(this.story)
                .issue(this.issue)
                .repository(this.repository)
                .warning(this.warning)
                .from(this.from)
                .to(this.to)
                .calls(this.calls);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "CorrectionPreview[revision, digest, targets, story, issue, repository, warning,"
                   + " from, to, calls]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String revision;
        private @Nullable String digest;
        private @Nullable List<Target> targets;
        private @Nullable String story;
        private @Nullable String issue;
        private @Nullable String repository;
        private @Nullable String warning;
        private @Nullable String from;
        private @Nullable String to;
        private @Nullable List<LabelCall> calls;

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
         * Sets story.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder story(final @Nullable String value) {
            this.story = value;
            return this;
        }

        /**
         * Sets issue.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder issue(final @Nullable String value) {
            this.issue = value;
            return this;
        }

        /**
         * Sets repository.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder repository(final @Nullable String value) {
            this.repository = value;
            return this;
        }

        /**
         * Sets warning.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder warning(final String value) {
            this.warning = value;
            return this;
        }

        /**
         * Sets from.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder from(final String value) {
            this.from = value;
            return this;
        }

        /**
         * Sets to.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder to(final String value) {
            this.to = value;
            return this;
        }

        /**
         * Sets calls.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder calls(final List<LabelCall> value) {
            this.calls = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public CorrectionPreview build() {
            return new CorrectionPreview(
                    Objects.requireNonNull(this.revision, "revision"),
                    Objects.requireNonNull(this.digest, "digest"),
                    Objects.requireNonNull(this.targets, "targets"),
                    this.story,
                    this.issue,
                    this.repository,
                    Objects.requireNonNull(this.warning, "warning"),
                    Objects.requireNonNull(this.from, "from"),
                    Objects.requireNonNull(this.to, "to"),
                    Objects.requireNonNull(this.calls, "calls"));
        }
    }
}
