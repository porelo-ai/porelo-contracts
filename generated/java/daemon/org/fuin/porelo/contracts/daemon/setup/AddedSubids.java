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
 * A line of the record: one range of subordinate ids in one of the two files.
 *
 * @param v The version of a document's form: 1.
 * @param by Who wrote a line of the record, and undoes what it names.
 * @param kind The member kind.
 * @param account A text of the record: a fixed set of characters, so that a line is read and
 *     written without a JSON parser.
 * @param ids uid for /etc/subuid, gid for /etc/subgid.
 * @param from The first of a range of subordinate ids, or how many it has.
 * @param count The first of a range of subordinate ids, or how many it has.
 */
public record AddedSubids(
        long v, Writer by, String kind, String account, IdFile ids, long from, long count)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<AddedSubids> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Long v = members_.required("v", Shapes.WHOLE);
                        final Writer by = members_.required("by", Shapes.word(Writer::of));
                        final String kind = members_.required("kind", Shapes.TEXT);
                        final String account = members_.required("account", Shapes.TEXT);
                        final IdFile ids = members_.required("ids", Shapes.word(IdFile::of));
                        final Long from = members_.required("from", Shapes.WHOLE);
                        final Long count = members_.required("count", Shapes.WHOLE);
                        if (!members_.sound()
                                || v == null
                                || by == null
                                || kind == null
                                || account == null
                                || ids == null
                                || from == null
                                || count == null) {
                            return null;
                        }
                        return new AddedSubids(v, by, kind, account, ids, from, count);
                    });

    /** Refuses a missing member and copies the lists. */
    public AddedSubids {
        Objects.requireNonNull(by, "by");
        Objects.requireNonNull(kind, "kind");
        Objects.requireNonNull(account, "account");
        Objects.requireNonNull(ids, "ids");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<AddedSubids> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("v", this.v);
        document.put("by", this.by.text());
        document.put("kind", this.kind);
        document.put("account", this.account);
        document.put("ids", this.ids.text());
        document.put("from", this.from);
        document.put("count", this.count);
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
                .account(this.account)
                .ids(this.ids)
                .from(this.from)
                .count(this.count);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "AddedSubids[v, by, kind, account, ids, from, count]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable Long v;
        private @Nullable Writer by;
        private @Nullable String kind;
        private @Nullable String account;
        private @Nullable IdFile ids;
        private @Nullable Long from;
        private @Nullable Long count;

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
         * Sets ids.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder ids(final IdFile value) {
            this.ids = value;
            return this;
        }

        /**
         * Sets from.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder from(final long value) {
            this.from = value;
            return this;
        }

        /**
         * Sets count.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder count(final long value) {
            this.count = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public AddedSubids build() {
            return new AddedSubids(
                    Objects.requireNonNull(this.v, "v"),
                    Objects.requireNonNull(this.by, "by"),
                    Objects.requireNonNull(this.kind, "kind"),
                    Objects.requireNonNull(this.account, "account"),
                    Objects.requireNonNull(this.ids, "ids"),
                    Objects.requireNonNull(this.from, "from"),
                    Objects.requireNonNull(this.count, "count"));
        }
    }
}
