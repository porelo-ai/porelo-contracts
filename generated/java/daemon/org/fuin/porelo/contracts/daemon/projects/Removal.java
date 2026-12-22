package org.fuin.porelo.contracts.daemon.projects;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * One thing a project deletion removes.
 *
 * @param kind MIRROR, IMAGE, BUILD, REGISTRY, UPSTREAM_RECORD or TASK.
 * @param what The thing itself - a path, an image name, a container name - as a person would
 *     recognise it.
 */
public record Removal(String kind, String what) implements WireRecord {

    /** How it is read. */
    public static final Shape<Removal> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String kind = members_.required("kind", Shapes.TEXT);
                        final String what = members_.required("what", Shapes.TEXT);
                        if (!members_.sound() || kind == null || what == null) {
                            return null;
                        }
                        return new Removal(kind, what);
                    });

    /** Refuses a missing member and copies the lists. */
    public Removal {
        Objects.requireNonNull(kind, "kind");
        Objects.requireNonNull(what, "what");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<Removal> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("kind", this.kind);
        document.put("what", this.what);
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
        return new Builder().kind(this.kind).what(this.what);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "Removal[kind, what]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String kind;
        private @Nullable String what;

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
         * Sets what.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder what(final String value) {
            this.what = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public Removal build() {
            return new Removal(
                    Objects.requireNonNull(this.kind, "kind"),
                    Objects.requireNonNull(this.what, "what"));
        }
    }
}
