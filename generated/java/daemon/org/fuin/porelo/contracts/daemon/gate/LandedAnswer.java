package org.fuin.porelo.contracts.daemon.gate;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The answer of Landed.
 *
 * @param landed The member landed.
 * @param commit The member commit.
 * @param detail The member detail.
 * @param endUnkept It landed, but the push's end could not be kept for the task that pushed it: a
 *     sentence for a person, saying so. Absent when the end was kept, there was none to keep, or it
 *     did not land.
 */
public record LandedAnswer(boolean landed, String commit, String detail, @Nullable String endUnkept)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<LandedAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Boolean landed = members_.required("landed", Shapes.TRUTH);
                        final String commit = members_.required("commit", Shapes.TEXT);
                        final String detail = members_.required("detail", Shapes.TEXT);
                        final String endUnkept = members_.optional("endUnkept", Shapes.TEXT);
                        if (!members_.sound()
                                || landed == null
                                || commit == null
                                || detail == null) {
                            return null;
                        }
                        return new LandedAnswer(landed, commit, detail, endUnkept);
                    });

    /** Refuses a missing member and copies the lists. */
    public LandedAnswer {
        Objects.requireNonNull(commit, "commit");
        Objects.requireNonNull(detail, "detail");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<LandedAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("landed", this.landed);
        document.put("commit", this.commit);
        document.put("detail", this.detail);
        if (this.endUnkept != null) {
            document.put("endUnkept", this.endUnkept);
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
                .landed(this.landed)
                .commit(this.commit)
                .detail(this.detail)
                .endUnkept(this.endUnkept);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "LandedAnswer[landed, commit, detail, endUnkept]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable Boolean landed;
        private @Nullable String commit;
        private @Nullable String detail;
        private @Nullable String endUnkept;

        private Builder() {}

        /**
         * Sets landed.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder landed(final boolean value) {
            this.landed = value;
            return this;
        }

        /**
         * Sets commit.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder commit(final String value) {
            this.commit = value;
            return this;
        }

        /**
         * Sets detail.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder detail(final String value) {
            this.detail = value;
            return this;
        }

        /**
         * Sets endUnkept.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder endUnkept(final @Nullable String value) {
            this.endUnkept = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public LandedAnswer build() {
            return new LandedAnswer(
                    Objects.requireNonNull(this.landed, "landed"),
                    Objects.requireNonNull(this.commit, "commit"),
                    Objects.requireNonNull(this.detail, "detail"),
                    this.endUnkept);
        }
    }
}
