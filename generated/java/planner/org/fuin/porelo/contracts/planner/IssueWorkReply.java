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
 * One issue's work at one revision.
 *
 * @param revision The store's revision the answer was read at; opaque to the window, which compares
 *     it only for equality. At most 200 printable characters without spaces, however many
 *     repositories the project has, since the window sends it back as the `Last-Event-ID` header.
 * @param work What the planner's runs know of one issue. An issue without work is at work in no
 *     run, asks nobody, has no reading rounds and no findings, and stands in no working state
 *     without a run: every flag false, attention NONE and no other member.
 */
public record IssueWorkReply(String revision, IssueWork work) implements WireRecord {

    /** How it is read. */
    public static final Shape<IssueWorkReply> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String revision = members_.required("revision", Shapes.TEXT);
                        final IssueWork work = members_.required("work", IssueWork.SHAPE);
                        if (!members_.sound() || revision == null || work == null) {
                            return null;
                        }
                        return new IssueWorkReply(revision, work);
                    });

    /** Refuses a missing member and copies the lists. */
    public IssueWorkReply {
        Objects.requireNonNull(revision, "revision");
        Objects.requireNonNull(work, "work");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<IssueWorkReply> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("revision", this.revision);
        document.put("work", this.work.toDocument());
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
        return new Builder().revision(this.revision).work(this.work);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "IssueWorkReply[revision, work]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String revision;
        private @Nullable IssueWork work;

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
         * Sets work.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder work(final IssueWork value) {
            this.work = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public IssueWorkReply build() {
            return new IssueWorkReply(
                    Objects.requireNonNull(this.revision, "revision"),
                    Objects.requireNonNull(this.work, "work"));
        }
    }
}
