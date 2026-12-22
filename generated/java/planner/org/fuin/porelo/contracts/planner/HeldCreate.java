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
 * What a held command that makes a new item makes: its title, the titles of the issues made with
 * it, whether the tracker told how its last try ended, and the one item that already stands under
 * its title. Every title is the person's own text, cleaned as a subject is, shown as plain text.
 *
 * @param title The new issue's or story's title.
 * @param issues For CREATE_IDEA, the titles of the new issues made with the story, in their order;
 *     absent otherwise.
 * @param outcomeKnown False when the command is the one the save's last try held, that try ended
 *     without the tracker saying whether it wrote, and the save is a window's of this source, so
 *     the item may already stand; true otherwise, as for a command still waiting behind it, which
 *     was never sent.
 * @param standing The one item of the board, or open issue of the project's repositories outside
 *     it, that has the title in the target repository, whenever it was made; absent while the
 *     outcome is known, when the board holds none or more than one, or when the board shown is not
 *     the target's.
 */
public record HeldCreate(
        String title,
        @Nullable List<String> issues,
        boolean outcomeKnown,
        @Nullable HeldStanding standing)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<HeldCreate> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String title = members_.required("title", Shapes.TEXT);
                        final List<String> issues =
                                members_.optional("issues", Shapes.list(Shapes.TEXT));
                        final Boolean outcomeKnown =
                                members_.required("outcomeKnown", Shapes.TRUTH);
                        final HeldStanding standing =
                                members_.optional("standing", HeldStanding.SHAPE);
                        if (!members_.sound() || title == null || outcomeKnown == null) {
                            return null;
                        }
                        return new HeldCreate(title, issues, outcomeKnown, standing);
                    });

    /** Refuses a missing member and copies the lists. */
    public HeldCreate {
        Objects.requireNonNull(title, "title");
        issues = issues == null ? null : List.copyOf(issues);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<HeldCreate> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("title", this.title);
        if (this.issues != null) {
            document.put("issues", this.issues);
        }
        document.put("outcomeKnown", this.outcomeKnown);
        if (this.standing != null) {
            document.put("standing", this.standing.toDocument());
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
                .title(this.title)
                .issues(this.issues)
                .outcomeKnown(this.outcomeKnown)
                .standing(this.standing);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "HeldCreate[title, issues, outcomeKnown, standing]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String title;
        private @Nullable List<String> issues;
        private @Nullable Boolean outcomeKnown;
        private @Nullable HeldStanding standing;

        private Builder() {}

        /**
         * Sets title.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder title(final String value) {
            this.title = value;
            return this;
        }

        /**
         * Sets issues.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder issues(final @Nullable List<String> value) {
            this.issues = value;
            return this;
        }

        /**
         * Sets outcomeKnown.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder outcomeKnown(final boolean value) {
            this.outcomeKnown = value;
            return this;
        }

        /**
         * Sets standing.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder standing(final @Nullable HeldStanding value) {
            this.standing = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public HeldCreate build() {
            return new HeldCreate(
                    Objects.requireNonNull(this.title, "title"),
                    this.issues,
                    Objects.requireNonNull(this.outcomeKnown, "outcomeKnown"),
                    this.standing);
        }
    }
}
