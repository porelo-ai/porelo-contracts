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
 * The answer of Comments.
 *
 * @param comments The member comments.
 * @param continues The member continues.
 */
public record CommentsAnswer(List<Comment> comments, boolean continues) implements WireRecord {

    /** How it is read. */
    public static final Shape<CommentsAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<Comment> comments =
                                members_.required("comments", Shapes.list(Comment.SHAPE));
                        final Boolean continues = members_.required("continues", Shapes.TRUTH);
                        if (!members_.sound() || comments == null || continues == null) {
                            return null;
                        }
                        return new CommentsAnswer(comments, continues);
                    });

    /** Refuses a missing member and copies the lists. */
    public CommentsAnswer {
        comments = List.copyOf(comments);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<CommentsAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("comments", Shapes.each(this.comments, each1 -> each1.toDocument()));
        document.put("continues", this.continues);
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
        return new Builder().comments(this.comments).continues(this.continues);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "CommentsAnswer[comments, continues]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<Comment> comments;
        private @Nullable Boolean continues;

        private Builder() {}

        /**
         * Sets comments.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder comments(final List<Comment> value) {
            this.comments = value;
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
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public CommentsAnswer build() {
            return new CommentsAnswer(
                    Objects.requireNonNull(this.comments, "comments"),
                    Objects.requireNonNull(this.continues, "continues"));
        }
    }
}
