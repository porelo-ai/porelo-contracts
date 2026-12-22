package org.fuin.porelo.contracts.planner;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * One issue at one revision.
 *
 * @param revision The store's revision the answer was read at; opaque to the window, which compares
 *     it only for equality. At most 200 printable characters without spaces, however many
 *     repositories the project has, since the window sends it back as the `Last-Event-ID` header.
 * @param issue One issue with its text and sub-issues.
 */
public record IssueReply(String revision, IssueDetail issue) implements WireRecord {

    /** How it is read. */
    public static final Shape<IssueReply> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String revision = members_.required("revision", Shapes.TEXT);
                        final IssueDetail issue = members_.required("issue", IssueDetail.SHAPE);
                        if (!members_.sound() || revision == null || issue == null) {
                            return null;
                        }
                        return new IssueReply(revision, issue);
                    });

    /** Refuses a missing member and copies the lists. */
    public IssueReply {
        Objects.requireNonNull(revision, "revision");
        Objects.requireNonNull(issue, "issue");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<IssueReply> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("revision", this.revision);
        document.put("issue", this.issue.toDocument());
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
        return new Builder().revision(this.revision).issue(this.issue);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "IssueReply[revision, issue]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String revision;
        private @Nullable IssueDetail issue;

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
         * Sets issue.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder issue(final IssueDetail value) {
            this.issue = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public IssueReply build() {
            return new IssueReply(
                    Objects.requireNonNull(this.revision, "revision"),
                    Objects.requireNonNull(this.issue, "issue"));
        }
    }
}
