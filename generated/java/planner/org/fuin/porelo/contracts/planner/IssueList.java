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
 * Issues at one revision: a whole story's with next null, or a page of those in no story.
 *
 * @param revision The store's revision the answer was read at; opaque to the window, which compares
 *     it only for equality. At most 200 printable characters without spaces, however many
 *     repositories the project has, since the window sends it back as the `Last-Event-ID` header.
 * @param issues The member issues.
 * @param next The next page cursor, or null when the selection is complete.
 */
public record IssueList(String revision, List<Issue> issues, @Nullable String next)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<IssueList> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String revision = members_.required("revision", Shapes.TEXT);
                        final List<Issue> issues =
                                members_.required("issues", Shapes.list(Issue.SHAPE));
                        final String next = members_.nullable("next", Shapes.TEXT);
                        if (!members_.sound() || revision == null || issues == null) {
                            return null;
                        }
                        return new IssueList(revision, issues, next);
                    });

    /** Refuses a missing member and copies the lists. */
    public IssueList {
        Objects.requireNonNull(revision, "revision");
        issues = List.copyOf(issues);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<IssueList> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("revision", this.revision);
        document.put("issues", Shapes.each(this.issues, each1 -> each1.toDocument()));
        document.put("next", this.next);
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
        return new Builder().revision(this.revision).issues(this.issues).next(this.next);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "IssueList[revision, issues, next]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String revision;
        private @Nullable List<Issue> issues;
        private @Nullable String next;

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
         * Sets issues.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder issues(final List<Issue> value) {
            this.issues = value;
            return this;
        }

        /**
         * Sets next.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder next(final @Nullable String value) {
            this.next = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public IssueList build() {
            return new IssueList(
                    Objects.requireNonNull(this.revision, "revision"),
                    Objects.requireNonNull(this.issues, "issues"),
                    this.next);
        }
    }
}
