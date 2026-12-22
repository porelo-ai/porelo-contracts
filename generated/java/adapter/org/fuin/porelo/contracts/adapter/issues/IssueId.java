package org.fuin.porelo.contracts.adapter.issues;

import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * An issue by its reference, or by the local id a batch gave one it creates; exactly one is set.
 *
 * @param ref The member ref.
 * @param local The member local.
 */
public record IssueId(@Nullable String ref, @Nullable String local) implements WireRecord {

    /** How it is read. */
    public static final Shape<IssueId> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String ref = members_.optional("ref", Shapes.TEXT);
                        final String local = members_.optional("local", Shapes.TEXT);
                        if (!members_.sound()) {
                            return null;
                        }
                        return new IssueId(ref, local);
                    });

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<IssueId> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        if (this.ref != null) {
            document.put("ref", this.ref);
        }
        if (this.local != null) {
            document.put("local", this.local);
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
        return new Builder().ref(this.ref).local(this.local);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "IssueId[ref, local]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String ref;
        private @Nullable String local;

        private Builder() {}

        /**
         * Sets ref.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder ref(final @Nullable String value) {
            this.ref = value;
            return this;
        }

        /**
         * Sets local.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder local(final @Nullable String value) {
            this.local = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public IssueId build() {
            return new IssueId(this.ref, this.local);
        }
    }
}
