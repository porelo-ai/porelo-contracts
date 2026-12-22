package org.fuin.porelo.contracts.daemon.vault;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The answer of Authorize.
 *
 * @param state The member state.
 * @param link The member link.
 * @param code The member code.
 * @param port The member port.
 * @param expiresIn The member expiresIn.
 * @param detail The member detail.
 */
public record AuthorizeAnswer(
        String state, String link, String code, long port, long expiresIn, String detail)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<AuthorizeAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String state = members_.required("state", Shapes.TEXT);
                        final String link = members_.required("link", Shapes.TEXT);
                        final String code = members_.required("code", Shapes.TEXT);
                        final Long port = members_.required("port", Shapes.WHOLE);
                        final Long expiresIn = members_.required("expiresIn", Shapes.WHOLE);
                        final String detail = members_.required("detail", Shapes.TEXT);
                        if (!members_.sound()
                                || state == null
                                || link == null
                                || code == null
                                || port == null
                                || expiresIn == null
                                || detail == null) {
                            return null;
                        }
                        return new AuthorizeAnswer(state, link, code, port, expiresIn, detail);
                    });

    /** Refuses a missing member and copies the lists. */
    public AuthorizeAnswer {
        Objects.requireNonNull(state, "state");
        Objects.requireNonNull(link, "link");
        Objects.requireNonNull(code, "code");
        Objects.requireNonNull(detail, "detail");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<AuthorizeAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("state", this.state);
        document.put("link", this.link);
        document.put("code", this.code);
        document.put("port", this.port);
        document.put("expiresIn", this.expiresIn);
        document.put("detail", this.detail);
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
                .state(this.state)
                .link(this.link)
                .code(this.code)
                .port(this.port)
                .expiresIn(this.expiresIn)
                .detail(this.detail);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "AuthorizeAnswer[state, link, code, port, expiresIn, detail]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String state;
        private @Nullable String link;
        private @Nullable String code;
        private @Nullable Long port;
        private @Nullable Long expiresIn;
        private @Nullable String detail;

        private Builder() {}

        /**
         * Sets state.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder state(final String value) {
            this.state = value;
            return this;
        }

        /**
         * Sets link.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder link(final String value) {
            this.link = value;
            return this;
        }

        /**
         * Sets code.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder code(final String value) {
            this.code = value;
            return this;
        }

        /**
         * Sets port.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder port(final long value) {
            this.port = value;
            return this;
        }

        /**
         * Sets expiresIn.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder expiresIn(final long value) {
            this.expiresIn = value;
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
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public AuthorizeAnswer build() {
            return new AuthorizeAnswer(
                    Objects.requireNonNull(this.state, "state"),
                    Objects.requireNonNull(this.link, "link"),
                    Objects.requireNonNull(this.code, "code"),
                    Objects.requireNonNull(this.port, "port"),
                    Objects.requireNonNull(this.expiresIn, "expiresIn"),
                    Objects.requireNonNull(this.detail, "detail"));
        }
    }
}
