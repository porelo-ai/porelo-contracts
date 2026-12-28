package org.fuin.porelo.contracts.daemon.taskcontrol;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * One open pull request from a branch of a checkout's repository.
 *
 * @param number Its number at the forge.
 * @param url Its https address, which StartReview takes.
 * @param title Its title as the forge has it; may be "".
 * @param target The branch it goes into; absent where the forge does not say.
 * @param task The task of this checkout that reviews it, such as "review-128"; absent when none
 *     does. Where several do, the one whose agent works now, else the newest; StartReview then
 *     answers SeveralReviews.
 * @param working Whether the agent of task works now, so that StartReview is refused; false without
 *     task.
 */
public record CheckoutPullRequest(
        long number,
        String url,
        String title,
        @Nullable String target,
        @Nullable String task,
        boolean working)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<CheckoutPullRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Long number = members_.required("number", Shapes.WHOLE);
                        final String url = members_.required("url", Shapes.TEXT);
                        final String title = members_.required("title", Shapes.TEXT);
                        final String target = members_.optional("target", Shapes.TEXT);
                        final String task = members_.optional("task", Shapes.TEXT);
                        final Boolean working = members_.required("working", Shapes.TRUTH);
                        if (!members_.sound()
                                || number == null
                                || url == null
                                || title == null
                                || working == null) {
                            return null;
                        }
                        return new CheckoutPullRequest(number, url, title, target, task, working);
                    });

    /** Refuses a missing member and copies the lists. */
    public CheckoutPullRequest {
        Objects.requireNonNull(url, "url");
        Objects.requireNonNull(title, "title");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<CheckoutPullRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("number", this.number);
        document.put("url", this.url);
        document.put("title", this.title);
        if (this.target != null) {
            document.put("target", this.target);
        }
        if (this.task != null) {
            document.put("task", this.task);
        }
        document.put("working", this.working);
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
                .number(this.number)
                .url(this.url)
                .title(this.title)
                .target(this.target)
                .task(this.task)
                .working(this.working);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "CheckoutPullRequest[number, url, title, target, task, working]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable Long number;
        private @Nullable String url;
        private @Nullable String title;
        private @Nullable String target;
        private @Nullable String task;
        private @Nullable Boolean working;

        private Builder() {}

        /**
         * Sets number.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder number(final long value) {
            this.number = value;
            return this;
        }

        /**
         * Sets url.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder url(final String value) {
            this.url = value;
            return this;
        }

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
         * Sets target.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder target(final @Nullable String value) {
            this.target = value;
            return this;
        }

        /**
         * Sets task.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder task(final @Nullable String value) {
            this.task = value;
            return this;
        }

        /**
         * Sets working.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder working(final boolean value) {
            this.working = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public CheckoutPullRequest build() {
            return new CheckoutPullRequest(
                    Objects.requireNonNull(this.number, "number"),
                    Objects.requireNonNull(this.url, "url"),
                    Objects.requireNonNull(this.title, "title"),
                    this.target,
                    this.task,
                    Objects.requireNonNull(this.working, "working"));
        }
    }
}
