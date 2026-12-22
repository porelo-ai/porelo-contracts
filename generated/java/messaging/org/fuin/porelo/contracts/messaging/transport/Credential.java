package org.fuin.porelo.contracts.messaging.transport;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * A credential the transport is given or borrows. An entry without a name, or without lent, lends
 * nothing.
 *
 * @param name The variable's name, `[A-Z][A-Z0-9_]*`. One that is borrowed begins, after `PORELO_`,
 *     with the transport's name and `_`, in any case.
 * @param as How it reaches a verb where the transport does not take its secrets on its standard
 *     input: "env".
 * @param lent The verbs it is borrowed for from the person's vault; "setup" and "enroll" alone are
 *     ever lent to.
 */
public record Credential(@Nullable String name, @Nullable String as, @Nullable List<String> lent)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<Credential> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String name = members_.optional("name", Shapes.TEXT);
                        final String as = members_.optional("as", Shapes.TEXT);
                        final List<String> lent =
                                members_.optional("lent", Shapes.list(Shapes.TEXT));
                        if (!members_.sound()) {
                            return null;
                        }
                        return new Credential(name, as, lent);
                    });

    /** Refuses a missing member and copies the lists. */
    public Credential {
        lent = lent == null ? null : List.copyOf(lent);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<Credential> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        if (this.name != null) {
            document.put("name", this.name);
        }
        if (this.as != null) {
            document.put("as", this.as);
        }
        if (this.lent != null) {
            document.put("lent", this.lent);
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
        return new Builder().name(this.name).as(this.as).lent(this.lent);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "Credential[name, as, lent]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String name;
        private @Nullable String as;
        private @Nullable List<String> lent;

        private Builder() {}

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
         * Sets as.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder as(final @Nullable String value) {
            this.as = value;
            return this;
        }

        /**
         * Sets lent.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder lent(final @Nullable List<String> value) {
            this.lent = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public Credential build() {
            return new Credential(this.name, this.as, this.lent);
        }
    }
}
