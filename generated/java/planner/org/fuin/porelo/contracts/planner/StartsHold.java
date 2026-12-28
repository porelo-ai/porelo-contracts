package org.fuin.porelo.contracts.planner;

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
 * One hold of the account's unattended starts, as Porelo lists it.
 *
 * @param kind emergency (the person's emergency stop), host (the host holds the starts), restart
 *     (Porelo holds the unattended starts after a restart until the person lifts it), or a kind not
 *     known, shown by its word and never as no hold.
 * @param id Names the hold, which its lift names.
 * @param since When it began; absent where Porelo gave no readable time.
 * @param by Who set it, as `&lt;kind&gt;:&lt;id&gt;` such as person:cli or host:porelo-host; absent
 *     where Porelo names nobody.
 * @param reasons For kind host, why the host holds (lock, down); absent for the other kinds.
 * @param liftable Whether the person lifts it on the machine's page of the window; a host's hold
 *     only the host lifts.
 */
public record StartsHold(
        String kind,
        String id,
        @Nullable String since,
        @Nullable String by,
        @Nullable List<String> reasons,
        boolean liftable)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<StartsHold> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String kind = members_.required("kind", Shapes.TEXT);
                        final String id = members_.required("id", Shapes.TEXT);
                        final String since = members_.optional("since", Shapes.TEXT);
                        final String by = members_.optional("by", Shapes.TEXT);
                        final List<String> reasons =
                                members_.optional("reasons", Shapes.list(Shapes.TEXT));
                        final Boolean liftable = members_.required("liftable", Shapes.TRUTH);
                        if (!members_.sound() || kind == null || id == null || liftable == null) {
                            return null;
                        }
                        return new StartsHold(kind, id, since, by, reasons, liftable);
                    });

    /** Refuses a missing member and copies the lists. */
    public StartsHold {
        Objects.requireNonNull(kind, "kind");
        Objects.requireNonNull(id, "id");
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
        if (this.since != null) {
            document.put("since", this.since);
        }
        if (this.by != null) {
            document.put("by", this.by);
        }
        if (this.reasons != null) {
            document.put("reasons", this.reasons);
        }
        document.put("liftable", this.liftable);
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
                .reasons(this.reasons)
                .liftable(this.liftable);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "StartsHold[kind, id, since, by, reasons, liftable]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String kind;
        private @Nullable String id;
        private @Nullable String since;
        private @Nullable String by;
        private @Nullable List<String> reasons;
        private @Nullable Boolean liftable;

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
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder since(final @Nullable String value) {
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
         * Sets liftable.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder liftable(final boolean value) {
            this.liftable = value;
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
                    this.since,
                    this.by,
                    this.reasons,
                    Objects.requireNonNull(this.liftable, "liftable"));
        }
    }
}
