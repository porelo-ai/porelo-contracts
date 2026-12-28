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
 * A line of the record: an account that was made.
 *
 * @param v The version of a document's form: 1.
 * @param by Who wrote a line of the record, and undoes what it names.
 * @param kind The member kind.
 * @param name A text of the record: a fixed set of characters, so that a line is read and written
 *     without a JSON parser.
 * @param uid The uid the script chose for it. An account of this name with another uid is not the
 *     one it made.
 */
public record AddedAccount(long v, Writer by, String kind, String name, long uid)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<AddedAccount> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Long v = members_.required("v", Shapes.WHOLE);
                        final Writer by = members_.required("by", Shapes.word(Writer::of));
                        final String kind = members_.required("kind", Shapes.TEXT);
                        final String name = members_.required("name", Shapes.TEXT);
                        final Long uid = members_.required("uid", Shapes.WHOLE);
                        if (!members_.sound()
                                || v == null
                                || by == null
                                || kind == null
                                || name == null
                                || uid == null) {
                            return null;
                        }
                        return new AddedAccount(v, by, kind, name, uid);
                    });

    /** Refuses a missing member and copies the lists. */
    public AddedAccount {
        Objects.requireNonNull(by, "by");
        Objects.requireNonNull(kind, "kind");
        Objects.requireNonNull(name, "name");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<AddedAccount> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("v", this.v);
        document.put("by", this.by.text());
        document.put("kind", this.kind);
        document.put("name", this.name);
        document.put("uid", this.uid);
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
        return new Builder().v(this.v).by(this.by).kind(this.kind).name(this.name).uid(this.uid);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "AddedAccount[v, by, kind, name, uid]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable Long v;
        private @Nullable Writer by;
        private @Nullable String kind;
        private @Nullable String name;
        private @Nullable Long uid;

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
         * Sets name.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder name(final String value) {
            this.name = value;
            return this;
        }

        /**
         * Sets uid.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder uid(final long value) {
            this.uid = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public AddedAccount build() {
            return new AddedAccount(
                    Objects.requireNonNull(this.v, "v"),
                    Objects.requireNonNull(this.by, "by"),
                    Objects.requireNonNull(this.kind, "kind"),
                    Objects.requireNonNull(this.name, "name"),
                    Objects.requireNonNull(this.uid, "uid"));
        }
    }
}
