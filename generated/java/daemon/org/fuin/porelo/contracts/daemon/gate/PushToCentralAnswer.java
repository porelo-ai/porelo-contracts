package org.fuin.porelo.contracts.daemon.gate;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The answer of PushToCentral.
 *
 * @param repository The member repository.
 * @param stage The member stage.
 * @param pushed The member pushed.
 * @param upToDate The member upToDate.
 */
public record PushToCentralAnswer(
        @Nullable String repository,
        @Nullable String stage,
        @Nullable List<String> pushed,
        @Nullable List<String> upToDate)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<PushToCentralAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String repository = members_.optional("repository", Shapes.TEXT);
                        final String stage = members_.optional("stage", Shapes.TEXT);
                        final List<String> pushed =
                                members_.optional("pushed", Shapes.list(Shapes.TEXT));
                        final List<String> upToDate =
                                members_.optional("upToDate", Shapes.list(Shapes.TEXT));
                        if (!members_.sound()) {
                            return null;
                        }
                        return new PushToCentralAnswer(repository, stage, pushed, upToDate);
                    });

    /** Refuses a missing member and copies the lists. */
    public PushToCentralAnswer {
        pushed = pushed == null ? null : List.copyOf(pushed);
        upToDate = upToDate == null ? null : List.copyOf(upToDate);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PushToCentralAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        if (this.repository != null) {
            document.put("repository", this.repository);
        }
        if (this.stage != null) {
            document.put("stage", this.stage);
        }
        if (this.pushed != null) {
            document.put("pushed", this.pushed);
        }
        if (this.upToDate != null) {
            document.put("upToDate", this.upToDate);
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
                .repository(this.repository)
                .stage(this.stage)
                .pushed(this.pushed)
                .upToDate(this.upToDate);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PushToCentralAnswer[repository, stage, pushed, upToDate]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String repository;
        private @Nullable String stage;
        private @Nullable List<String> pushed;
        private @Nullable List<String> upToDate;

        private Builder() {}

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
         * Sets stage.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder stage(final @Nullable String value) {
            this.stage = value;
            return this;
        }

        /**
         * Sets pushed.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder pushed(final @Nullable List<String> value) {
            this.pushed = value;
            return this;
        }

        /**
         * Sets upToDate.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder upToDate(final @Nullable List<String> value) {
            this.upToDate = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PushToCentralAnswer build() {
            return new PushToCentralAnswer(this.repository, this.stage, this.pushed, this.upToDate);
        }
    }
}
