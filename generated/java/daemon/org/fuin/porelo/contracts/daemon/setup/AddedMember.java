package org.fuin.porelo.contracts.daemon.setup;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * A line of the record: an account that was put into a group.
 *
 * @param v The version of a document's form: 1.
 * @param by Who wrote a line of the record, and undoes what it names.
 * @param kind The member kind.
 * @param group A text of the record: a fixed set of characters, so that a line is read and written
 *     without a JSON parser.
 * @param account A text of the record: a fixed set of characters, so that a line is read and
 *     written without a JSON parser.
 */
public record AddedMember(long v, Writer by, String kind, String group, String account)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<AddedMember> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Long v = members_.required("v", Shapes.WHOLE);
                        final Writer by = members_.required("by", Shapes.word(Writer::of));
                        final String kind = members_.required("kind", Shapes.TEXT);
                        final String group = members_.required("group", Shapes.TEXT);
                        final String account = members_.required("account", Shapes.TEXT);
                        if (!members_.sound()
                                || v == null
                                || by == null
                                || kind == null
                                || group == null
                                || account == null) {
                            return null;
                        }
                        return new AddedMember(v, by, kind, group, account);
                    });

    /** Refuses a missing member and copies the lists. */
    public AddedMember {
        Objects.requireNonNull(by, "by");
        Objects.requireNonNull(kind, "kind");
        Objects.requireNonNull(group, "group");
        Objects.requireNonNull(account, "account");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<AddedMember> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("v", this.v);
        document.put("by", this.by.text());
        document.put("kind", this.kind);
        document.put("group", this.group);
        document.put("account", this.account);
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
                .v(this.v)
                .by(this.by)
                .kind(this.kind)
                .group(this.group)
                .account(this.account);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "AddedMember[v, by, kind, group, account]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable Long v;
        private @Nullable Writer by;
        private @Nullable String kind;
        private @Nullable String group;
        private @Nullable String account;

        private Builder() {}

        /**
         * Sets v.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder v(final long value) {
            this.v = value;
            return this;
        }

        /**
         * Sets by.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder by(final Writer value) {
            this.by = value;
            return this;
        }

        /**
         * Sets kind.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder kind(final String value) {
            this.kind = value;
            return this;
        }

        /**
         * Sets group.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder group(final String value) {
            this.group = value;
            return this;
        }

        /**
         * Sets account.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder account(final String value) {
            this.account = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public AddedMember build() {
            return new AddedMember(
                    Objects.requireNonNull(this.v, "v"),
                    Objects.requireNonNull(this.by, "by"),
                    Objects.requireNonNull(this.kind, "kind"),
                    Objects.requireNonNull(this.group, "group"),
                    Objects.requireNonNull(this.account, "account"));
        }
    }
}
