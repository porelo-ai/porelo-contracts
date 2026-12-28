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
 * One thing that stays. Which members it has, its kind says.
 *
 * @param kind - account: the account of a service, such as porelo-forge; `name`. - every other
 *     kind: as Going has it.
 * @param name The member name.
 * @param group The member group.
 * @param account The member account.
 * @param why before: it was there before Porelo. unrecorded: it was set up before there was a
 *     record, so nobody can say whose it is. used: something that stays still uses it.
 */
public record Staying(
        String kind,
        @Nullable String name,
        @Nullable String group,
        @Nullable String account,
        String why)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<Staying> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String kind = members_.required("kind", Shapes.TEXT);
                        final String name = members_.optional("name", Shapes.TEXT);
                        final String group = members_.optional("group", Shapes.TEXT);
                        final String account = members_.optional("account", Shapes.TEXT);
                        final String why = members_.required("why", Shapes.TEXT);
                        if (!members_.sound() || kind == null || why == null) {
                            return null;
                        }
                        return new Staying(kind, name, group, account, why);
                    });

    /** Refuses a missing member and copies the lists. */
    public Staying {
        Objects.requireNonNull(kind, "kind");
        Objects.requireNonNull(why, "why");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<Staying> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("kind", this.kind);
        if (this.name != null) {
            document.put("name", this.name);
        }
        if (this.group != null) {
            document.put("group", this.group);
        }
        if (this.account != null) {
            document.put("account", this.account);
        }
        document.put("why", this.why);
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
                .kind(this.kind)
                .name(this.name)
                .group(this.group)
                .account(this.account)
                .why(this.why);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "Staying[kind, name, group, account, why]";
    }

    /** The words {@code kind} has today; a reader passes over one it does not know. */
    public static final class KindWords {
        /** package. */
        public static final String PACKAGE = "package";

        /** source. */
        public static final String SOURCE = "source";

        /** linger. */
        public static final String LINGER = "linger";

        /** subids. */
        public static final String SUBIDS = "subids";

        /** group. */
        public static final String GROUP = "group";

        /** member. */
        public static final String MEMBER = "member";

        /** feature. */
        public static final String FEATURE = "feature";

        /** account. */
        public static final String ACCOUNT = "account";

        private KindWords() {
            throw new UnsupportedOperationException("Utility class");
        }
    }

    /** The words {@code why} has today; a reader passes over one it does not know. */
    public static final class WhyWords {
        /** before. */
        public static final String BEFORE = "before";

        /** unrecorded. */
        public static final String UNRECORDED = "unrecorded";

        /** used. */
        public static final String USED = "used";

        private WhyWords() {
            throw new UnsupportedOperationException("Utility class");
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String kind;
        private @Nullable String name;
        private @Nullable String group;
        private @Nullable String account;
        private @Nullable String why;

        private Builder() {}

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
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder name(final @Nullable String value) {
            this.name = value;
            return this;
        }

        /**
         * Sets group.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder group(final @Nullable String value) {
            this.group = value;
            return this;
        }

        /**
         * Sets account.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder account(final @Nullable String value) {
            this.account = value;
            return this;
        }

        /**
         * Sets why.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder why(final String value) {
            this.why = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public Staying build() {
            return new Staying(
                    Objects.requireNonNull(this.kind, "kind"),
                    this.name,
                    this.group,
                    this.account,
                    Objects.requireNonNull(this.why, "why"));
        }
    }
}
