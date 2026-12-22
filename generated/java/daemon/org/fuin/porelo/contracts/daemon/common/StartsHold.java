package org.fuin.porelo.contracts.daemon.common;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * One thing that keeps the account's unattended starts back. kind is restart, after a restart of
 * the host until the person says Go on; emergency, after an emergency stop (Panic) until the person
 * lifts it; host, set by the host's administration while it locks the person or is taken down, and
 * lifted only by it. A client shows a kind it does not know by its word, never as no hold. id names
 * this one hold: a lift names it, and a hold set anew (a second restart) has another. since is when
 * it began, ISO-8601 UTC, "" where it cannot be read. by names who set it, as
 * "&lt;kind&gt;:&lt;id&gt;" (person:cli, person:socket, host:porelo-host); absent for a restart.
 * reasons, for kind host only: lock, down, or both.
 *
 * @param kind The member kind.
 * @param id The member id.
 * @param since The member since.
 * @param by The member by.
 * @param reasons The member reasons.
 */
public record StartsHold(
        String kind, String id, String since, @Nullable String by, @Nullable List<String> reasons)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<StartsHold> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String kind = members_.required("kind", Shapes.TEXT);
                        final String id = members_.required("id", Shapes.TEXT);
                        final String since = members_.required("since", Shapes.TEXT);
                        final String by = members_.optional("by", Shapes.TEXT);
                        final List<String> reasons =
                                members_.optional("reasons", Shapes.list(Shapes.TEXT));
                        if (!members_.sound() || kind == null || id == null || since == null) {
                            return null;
                        }
                        return new StartsHold(kind, id, since, by, reasons);
                    });

    /** Refuses a missing member and copies the lists. */
    public StartsHold {
        Objects.requireNonNull(kind, "kind");
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(since, "since");
        reasons = reasons == null ? null : List.copyOf(reasons);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<StartsHold> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("kind", this.kind);
        document.put("id", this.id);
        document.put("since", this.since);
        if (this.by != null) {
            document.put("by", this.by);
        }
        if (this.reasons != null) {
            document.put("reasons", this.reasons);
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
                .kind(this.kind)
                .id(this.id)
                .since(this.since)
                .by(this.by)
                .reasons(this.reasons);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "StartsHold[kind, id, since, by, reasons]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String kind;
        private @Nullable String id;
        private @Nullable String since;
        private @Nullable String by;
        private @Nullable List<String> reasons;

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
         * Sets id.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder id(final String value) {
            this.id = value;
            return this;
        }

        /**
         * Sets since.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder since(final String value) {
            this.since = value;
            return this;
        }

        /**
         * Sets by.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder by(final @Nullable String value) {
            this.by = value;
            return this;
        }

        /**
         * Sets reasons.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder reasons(final @Nullable List<String> value) {
            this.reasons = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public StartsHold build() {
            return new StartsHold(
                    Objects.requireNonNull(this.kind, "kind"),
                    Objects.requireNonNull(this.id, "id"),
                    Objects.requireNonNull(this.since, "since"),
                    this.by,
                    this.reasons);
        }
    }
}
