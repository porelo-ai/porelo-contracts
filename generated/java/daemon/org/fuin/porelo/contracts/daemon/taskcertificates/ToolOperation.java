package org.fuin.porelo.contracts.daemon.taskcertificates;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.fuin.porelo.contracts.daemon.common.ToolAccess;
import org.jspecify.annotations.Nullable;

/**
 * One operation of a service.
 *
 * @param name The service's name for it; absent for sampling alone.
 * @param kind What a task may ask a service for. Sampling is the server asking the task's model,
 *     and has no name.
 * @param access What the service says it does; absent when it does not say, and then no grant by
 *     access covers it.
 */
public record ToolOperation(@Nullable String name, OperationKind kind, @Nullable ToolAccess access)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<ToolOperation> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String name = members_.optional("name", Shapes.TEXT);
                        final OperationKind kind =
                                members_.required("kind", Shapes.word(OperationKind::of));
                        final ToolAccess access =
                                members_.optional("access", Shapes.word(ToolAccess::of));
                        if (!members_.sound() || kind == null) {
                            return null;
                        }
                        return new ToolOperation(name, kind, access);
                    });

    /** Refuses a missing member and copies the lists. */
    public ToolOperation {
        Objects.requireNonNull(kind, "kind");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ToolOperation> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        if (this.name != null) {
            document.put("name", this.name);
        }
        document.put("kind", this.kind.text());
        if (this.access != null) {
            document.put("access", this.access.text());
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
        return new Builder().name(this.name).kind(this.kind).access(this.access);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ToolOperation[name, kind, access]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String name;
        private @Nullable OperationKind kind;
        private @Nullable ToolAccess access;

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
         * Sets kind.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder kind(final OperationKind value) {
            this.kind = value;
            return this;
        }

        /**
         * Sets access.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder access(final @Nullable ToolAccess value) {
            this.access = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ToolOperation build() {
            return new ToolOperation(
                    this.name, Objects.requireNonNull(this.kind, "kind"), this.access);
        }
    }
}
