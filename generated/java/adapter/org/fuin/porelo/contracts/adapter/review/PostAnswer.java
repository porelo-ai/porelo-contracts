package org.fuin.porelo.contracts.adapter.review;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The answer of Post.
 *
 * @param thread The member thread.
 */
public record PostAnswer(String thread) implements WireRecord {

    /** How it is read. */
    public static final Shape<PostAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String thread = members_.required("thread", Shapes.TEXT);
                        if (!members_.sound() || thread == null) {
                            return null;
                        }
                        return new PostAnswer(thread);
                    });

    /** Refuses a missing member and copies the lists. */
    public PostAnswer {
        Objects.requireNonNull(thread, "thread");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PostAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("thread", this.thread);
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
        return new Builder().thread(this.thread);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PostAnswer[thread]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String thread;

        private Builder() {}

        /**
         * Sets thread.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder thread(final String value) {
            this.thread = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PostAnswer build() {
            return new PostAnswer(Objects.requireNonNull(this.thread, "thread"));
        }
    }
}
