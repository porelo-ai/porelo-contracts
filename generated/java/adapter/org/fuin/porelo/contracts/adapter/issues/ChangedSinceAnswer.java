package org.fuin.porelo.contracts.adapter.issues;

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
 * The answer of ChangedSince.
 *
 * @param changed The member changed.
 * @param gone The member gone.
 * @param whole The member whole.
 * @param failed The member failed.
 * @param read The member read.
 * @param continues The member continues.
 * @param token The member token.
 */
public record ChangedSinceAnswer(
        List<Issue> changed,
        List<String> gone,
        boolean whole,
        Map<String, Failure> failed,
        long read,
        boolean continues,
        @Nullable String token)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<ChangedSinceAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<Issue> changed =
                                members_.required("changed", Shapes.list(Issue.SHAPE));
                        final List<String> gone =
                                members_.required("gone", Shapes.list(Shapes.TEXT));
                        final Boolean whole = members_.required("whole", Shapes.TRUTH);
                        final Map<String, Failure> failed =
                                members_.required("failed", Shapes.map(Failure.SHAPE));
                        final Long read = members_.required("read", Shapes.WHOLE);
                        final Boolean continues = members_.required("continues", Shapes.TRUTH);
                        final String token = members_.optional("token", Shapes.TEXT);
                        if (!members_.sound()
                                || changed == null
                                || gone == null
                                || whole == null
                                || failed == null
                                || read == null
                                || continues == null) {
                            return null;
                        }
                        return new ChangedSinceAnswer(
                                changed, gone, whole, failed, read, continues, token);
                    });

    /** Refuses a missing member and copies the lists. */
    public ChangedSinceAnswer {
        changed = List.copyOf(changed);
        gone = List.copyOf(gone);
        failed = Shapes.copy(failed);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ChangedSinceAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("changed", Shapes.each(this.changed, each1 -> each1.toDocument()));
        document.put("gone", this.gone);
        document.put("whole", this.whole);
        document.put("failed", Shapes.eachValue(this.failed, each1 -> each1.toDocument()));
        document.put("read", this.read);
        document.put("continues", this.continues);
        if (this.token != null) {
            document.put("token", this.token);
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
                .changed(this.changed)
                .gone(this.gone)
                .whole(this.whole)
                .failed(this.failed)
                .read(this.read)
                .continues(this.continues)
                .token(this.token);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ChangedSinceAnswer[changed, gone, whole, failed, read, continues, token]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<Issue> changed;
        private @Nullable List<String> gone;
        private @Nullable Boolean whole;
        private @Nullable Map<String, Failure> failed;
        private @Nullable Long read;
        private @Nullable Boolean continues;
        private @Nullable String token;

        private Builder() {}

        /**
         * Sets changed.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder changed(final List<Issue> value) {
            this.changed = value;
            return this;
        }

        /**
         * Sets gone.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder gone(final List<String> value) {
            this.gone = value;
            return this;
        }

        /**
         * Sets whole.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder whole(final boolean value) {
            this.whole = value;
            return this;
        }

        /**
         * Sets failed.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder failed(final Map<String, Failure> value) {
            this.failed = value;
            return this;
        }

        /**
         * Sets read.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder read(final long value) {
            this.read = value;
            return this;
        }

        /**
         * Sets continues.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder continues(final boolean value) {
            this.continues = value;
            return this;
        }

        /**
         * Sets token.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder token(final @Nullable String value) {
            this.token = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ChangedSinceAnswer build() {
            return new ChangedSinceAnswer(
                    Objects.requireNonNull(this.changed, "changed"),
                    Objects.requireNonNull(this.gone, "gone"),
                    Objects.requireNonNull(this.whole, "whole"),
                    Objects.requireNonNull(this.failed, "failed"),
                    Objects.requireNonNull(this.read, "read"),
                    Objects.requireNonNull(this.continues, "continues"),
                    this.token);
        }
    }
}
