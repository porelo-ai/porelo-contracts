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
 * The breaches of the stories' rules at a revision.
 *
 * @param revision The store's revision the answer was read at; opaque to the window, which compares
 *     it only for equality. At most 200 printable characters without spaces, however many
 *     repositories the project has, since the window sends it back as the `Last-Event-ID` header.
 * @param breaches The member breaches.
 */
public record Breaches(String revision, List<Breach> breaches) implements WireRecord {

    /** How it is read. */
    public static final Shape<Breaches> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String revision = members_.required("revision", Shapes.TEXT);
                        final List<Breach> breaches =
                                members_.required("breaches", Shapes.list(Breach.SHAPE));
                        if (!members_.sound() || revision == null || breaches == null) {
                            return null;
                        }
                        return new Breaches(revision, breaches);
                    });

    /** Refuses a missing member and copies the lists. */
    public Breaches {
        Objects.requireNonNull(revision, "revision");
        breaches = List.copyOf(breaches);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<Breaches> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("revision", this.revision);
        document.put("breaches", Shapes.each(this.breaches, each1 -> each1.toDocument()));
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
        return new Builder().revision(this.revision).breaches(this.breaches);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "Breaches[revision, breaches]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String revision;
        private @Nullable List<Breach> breaches;

        private Builder() {}

        /**
         * Sets revision.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder revision(final String value) {
            this.revision = value;
            return this;
        }

        /**
         * Sets breaches.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder breaches(final List<Breach> value) {
            this.breaches = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public Breaches build() {
            return new Breaches(
                    Objects.requireNonNull(this.revision, "revision"),
                    Objects.requireNonNull(this.breaches, "breaches"));
        }
    }
}
