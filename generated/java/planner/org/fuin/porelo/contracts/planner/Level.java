package org.fuin.porelo.contracts.planner;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.DraftReading;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The record Level.
 *
 * @param level How much the planner's log holds, the least first; INFO when none was set.
 */
public record Level(LogLevel level) implements WireRecord {

    /** How it is read. */
    public static final Shape<Level> SHAPE =
            Shapes.object(
                    members_ -> {
                        final LogLevel level =
                                members_.required("level", Shapes.word(LogLevel::of));
                        if (!members_.sound() || level == null) {
                            return null;
                        }
                        return new Level(level);
                    });

    /** Refuses a missing member and copies the lists. */
    public Level {
        Objects.requireNonNull(level, "level");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<Level> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    /**
     * Reads what can be read of a document already parsed.
     *
     * @param document What Json parsed.
     * @return The draft and every fault, the same as {@link #read} gives.
     */
    public static DraftReading<Draft> readDraft(final @Nullable Object document) {
        return Shapes.readDraft(Draft.SHAPE, Draft.EMPTY, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("level", this.level.text());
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
        return new Builder().level(this.level);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "Level[level]";
    }

    /**
     * What could be read; a member is absent when it was missing or unreadable, and the faults say
     * which.
     *
     * @param level As {@link Level#level}.
     */
    public record Draft(@Nullable LogLevel level) {

        /** How it is read. */
        public static final Shape<Draft> SHAPE =
                Shapes.object(
                        members_ ->
                                new Draft(members_.required("level", Shapes.word(LogLevel::of))));

        /** The draft with nothing in it. */
        public static final Draft EMPTY = new Draft(null);

        /** Names the members, never a value. */
        @Override
        public String toString() {
            return "Level.Draft[level]";
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable LogLevel level;

        private Builder() {}

        /**
         * Sets level.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder level(final LogLevel value) {
            this.level = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public Level build() {
            return new Level(Objects.requireNonNull(this.level, "level"));
        }
    }
}
