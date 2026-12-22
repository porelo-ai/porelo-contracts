package org.fuin.porelo.contracts.daemon.machine;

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
 * The answer of Tighten.
 *
 * @param found How many paths were found loose.
 * @param changes Each path tightened, or to be in a dry run, parents first.
 * @param left Each path found loose and not changed, or that would not be. Never left out in
 *     silence.
 */
public record TightenAnswer(long found, List<TightenedPath> changes, List<LeftLoose> left)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<TightenAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Long found = members_.required("found", Shapes.WHOLE);
                        final List<TightenedPath> changes =
                                members_.required("changes", Shapes.list(TightenedPath.SHAPE));
                        final List<LeftLoose> left =
                                members_.required("left", Shapes.list(LeftLoose.SHAPE));
                        if (!members_.sound() || found == null || changes == null || left == null) {
                            return null;
                        }
                        return new TightenAnswer(found, changes, left);
                    });

    /** Refuses a missing member and copies the lists. */
    public TightenAnswer {
        changes = List.copyOf(changes);
        left = List.copyOf(left);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<TightenAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("found", this.found);
        document.put("changes", Shapes.each(this.changes, each1 -> each1.toDocument()));
        document.put("left", Shapes.each(this.left, each1 -> each1.toDocument()));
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
        return new Builder().found(this.found).changes(this.changes).left(this.left);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "TightenAnswer[found, changes, left]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable Long found;
        private @Nullable List<TightenedPath> changes;
        private @Nullable List<LeftLoose> left;

        private Builder() {}

        /**
         * Sets found.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder found(final long value) {
            this.found = value;
            return this;
        }

        /**
         * Sets changes.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder changes(final List<TightenedPath> value) {
            this.changes = value;
            return this;
        }

        /**
         * Sets left.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder left(final List<LeftLoose> value) {
            this.left = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public TightenAnswer build() {
            return new TightenAnswer(
                    Objects.requireNonNull(this.found, "found"),
                    Objects.requireNonNull(this.changes, "changes"),
                    Objects.requireNonNull(this.left, "left"));
        }
    }
}
