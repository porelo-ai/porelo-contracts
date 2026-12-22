package org.fuin.porelo.contracts.daemon.projects;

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
 * One thing Prune found.
 *
 * @param kind PROJECT, TASK, IMAGE, BUILD, RECORD, VAULT or SOCKET.
 * @param name A project, a container, an image, a path or a vault entry.
 * @param what What of it goes, as a person recognises it.
 * @param holds What it holds that nobody has looked at, or why it was not removed; "" for what
 *     goes.
 */
public record PrunedThing(String kind, String name, List<String> what, String holds)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<PrunedThing> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String kind = members_.required("kind", Shapes.TEXT);
                        final String name = members_.required("name", Shapes.TEXT);
                        final List<String> what =
                                members_.required("what", Shapes.list(Shapes.TEXT));
                        final String holds = members_.required("holds", Shapes.TEXT);
                        if (!members_.sound()
                                || kind == null
                                || name == null
                                || what == null
                                || holds == null) {
                            return null;
                        }
                        return new PrunedThing(kind, name, what, holds);
                    });

    /** Refuses a missing member and copies the lists. */
    public PrunedThing {
        Objects.requireNonNull(kind, "kind");
        Objects.requireNonNull(name, "name");
        what = List.copyOf(what);
        Objects.requireNonNull(holds, "holds");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PrunedThing> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("kind", this.kind);
        document.put("name", this.name);
        document.put("what", this.what);
        document.put("holds", this.holds);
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
        return new Builder().kind(this.kind).name(this.name).what(this.what).holds(this.holds);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PrunedThing[kind, name, what, holds]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String kind;
        private @Nullable String name;
        private @Nullable List<String> what;
        private @Nullable String holds;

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
         * @param value The value.
         * @return This builder.
         */
        public Builder name(final String value) {
            this.name = value;
            return this;
        }

        /**
         * Sets what.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder what(final List<String> value) {
            this.what = value;
            return this;
        }

        /**
         * Sets holds.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder holds(final String value) {
            this.holds = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PrunedThing build() {
            return new PrunedThing(
                    Objects.requireNonNull(this.kind, "kind"),
                    Objects.requireNonNull(this.name, "name"),
                    Objects.requireNonNull(this.what, "what"),
                    Objects.requireNonNull(this.holds, "holds"));
        }
    }
}
