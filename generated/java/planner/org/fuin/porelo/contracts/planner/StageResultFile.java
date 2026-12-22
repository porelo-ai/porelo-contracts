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
 * The result format porelo-stage-result-1, as a readiness check's task wrote it to readiness.json,
 * of at most 1048576 bytes, as Porelo's Result hands it: one entry per issue the order named. A
 * story's analysis and estimate are analyses of the analysis module and hand back no such file.
 * READINESS needs ready and takes nothing else for a ready issue, and lacks and why for an issue
 * not ready. No text holds a control or direction character; lengths are in code points. Unknown
 * members are refused, so a later format changes format.
 *
 * @param format The member format.
 * @param kind The member kind.
 * @param issues The member issues.
 */
public record StageResultFile(String format, StageResultKind kind, List<StageResultIssue> issues)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<StageResultFile> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String format = members_.required("format", Shapes.TEXT);
                        final StageResultKind kind =
                                members_.required("kind", Shapes.word(StageResultKind::of));
                        final List<StageResultIssue> issues =
                                members_.required("issues", Shapes.list(StageResultIssue.SHAPE));
                        if (!members_.sound() || format == null || kind == null || issues == null) {
                            return null;
                        }
                        return new StageResultFile(format, kind, issues);
                    });

    /** Refuses a missing member and copies the lists. */
    public StageResultFile {
        Objects.requireNonNull(format, "format");
        Objects.requireNonNull(kind, "kind");
        issues = List.copyOf(issues);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<StageResultFile> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("format", this.format);
        document.put("kind", this.kind.text());
        document.put("issues", Shapes.each(this.issues, each1 -> each1.toDocument()));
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
        return new Builder().format(this.format).kind(this.kind).issues(this.issues);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "StageResultFile[format, kind, issues]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String format;
        private @Nullable StageResultKind kind;
        private @Nullable List<StageResultIssue> issues;

        private Builder() {}

        /**
         * Sets format.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder format(final String value) {
            this.format = value;
            return this;
        }

        /**
         * Sets kind.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder kind(final StageResultKind value) {
            this.kind = value;
            return this;
        }

        /**
         * Sets issues.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder issues(final List<StageResultIssue> value) {
            this.issues = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public StageResultFile build() {
            return new StageResultFile(
                    Objects.requireNonNull(this.format, "format"),
                    Objects.requireNonNull(this.kind, "kind"),
                    Objects.requireNonNull(this.issues, "issues"));
        }
    }
}
