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
 * The request of StartReview.
 *
 * @param checkout The checkout's path on this machine; one that is not absolute is
 *     InvalidParameter.
 * @param url The pull request's address, exactly as CheckoutPullRequest.url gave it.
 * @param agent The agent that reviews, by the name Agents reports. May be left out where one is
 *     installed; left out where several are, it is AgentNotNamed.
 * @param text What the person adds to the prompt every review is given.
 * @param certify As Start's certify: asks the person's own computer for the task's certificate, on
 *     a stream only.
 * @param online Whether the review is online; absent or false is guarded, also where the task that
 *     reviews the pull request is online. A task that runs again keeps its class, so one that is
 *     online is named with true every time; the other class is ReviewKeepsClass.
 */
public record StartReviewRequest(
        String checkout,
        String url,
        @Nullable String agent,
        @Nullable String text,
        @Nullable Boolean certify,
        @Nullable Boolean online)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<StartReviewRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String checkout = members_.required("checkout", Shapes.TEXT);
                        final String url = members_.required("url", Shapes.TEXT);
                        final String agent = members_.optional("agent", Shapes.TEXT);
                        final String text = members_.optional("text", Shapes.TEXT);
                        final Boolean certify = members_.optional("certify", Shapes.TRUTH);
                        final Boolean online = members_.optional("online", Shapes.TRUTH);
                        if (!members_.sound() || checkout == null || url == null) {
                            return null;
                        }
                        return new StartReviewRequest(checkout, url, agent, text, certify, online);
                    });

    /** Refuses a missing member and copies the lists. */
    public StartReviewRequest {
        Objects.requireNonNull(checkout, "checkout");
        Objects.requireNonNull(url, "url");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<StartReviewRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("checkout", this.checkout);
        document.put("url", this.url);
        if (this.agent != null) {
            document.put("agent", this.agent);
        }
        if (this.text != null) {
            document.put("text", this.text);
        }
        if (this.certify != null) {
            document.put("certify", this.certify);
        }
        if (this.online != null) {
            document.put("online", this.online);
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
                .checkout(this.checkout)
                .url(this.url)
                .agent(this.agent)
                .text(this.text)
                .certify(this.certify)
                .online(this.online);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "StartReviewRequest[checkout, url, agent, text, certify, online]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String checkout;
        private @Nullable String url;
        private @Nullable String agent;
        private @Nullable String text;
        private @Nullable Boolean certify;
        private @Nullable Boolean online;

        private Builder() {}

        /**
         * Sets checkout.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder checkout(final String value) {
            this.checkout = value;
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
         * Sets agent.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder agent(final @Nullable String value) {
            this.agent = value;
            return this;
        }

        /**
         * Sets text.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder text(final @Nullable String value) {
            this.text = value;
            return this;
        }

        /**
         * Sets certify.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder certify(final @Nullable Boolean value) {
            this.certify = value;
            return this;
        }

        /**
         * Sets online.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder online(final @Nullable Boolean value) {
            this.online = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public StartReviewRequest build() {
            return new StartReviewRequest(
                    Objects.requireNonNull(this.checkout, "checkout"),
                    Objects.requireNonNull(this.url, "url"),
                    this.agent,
                    this.text,
                    this.certify,
                    this.online);
        }
    }
}
