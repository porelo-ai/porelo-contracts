package org.fuin.porelo.contracts.daemon.taskcontrol;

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
 * What a person is told once before the first task that lacks these protections under this runtime.
 *
 * @param runtime As Task.runtime, for the task this start would make.
 * @param lacks As Task.lacks, for the task this start would make.
 * @param id What StartRequest.runtimeNoticeShown takes. Given by the daemon, never made by a
 *     client.
 */
public record RuntimeNotice(String runtime, List<String> lacks, String id) implements WireRecord {

    /** How it is read. */
    public static final Shape<RuntimeNotice> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String runtime = members_.required("runtime", Shapes.TEXT);
                        final List<String> lacks =
                                members_.required("lacks", Shapes.list(Shapes.TEXT));
                        final String id = members_.required("id", Shapes.TEXT);
                        if (!members_.sound() || runtime == null || lacks == null || id == null) {
                            return null;
                        }
                        return new RuntimeNotice(runtime, lacks, id);
                    });

    /** Refuses a missing member and copies the lists. */
    public RuntimeNotice {
        Objects.requireNonNull(runtime, "runtime");
        lacks = List.copyOf(lacks);
        Objects.requireNonNull(id, "id");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<RuntimeNotice> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("runtime", this.runtime);
        document.put("lacks", this.lacks);
        document.put("id", this.id);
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
        return new Builder().runtime(this.runtime).lacks(this.lacks).id(this.id);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "RuntimeNotice[runtime, lacks, id]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String runtime;
        private @Nullable List<String> lacks;
        private @Nullable String id;

        private Builder() {}

        /**
         * Sets runtime.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder runtime(final String value) {
            this.runtime = value;
            return this;
        }

        /**
         * Sets lacks.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder lacks(final List<String> value) {
            this.lacks = value;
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
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public RuntimeNotice build() {
            return new RuntimeNotice(
                    Objects.requireNonNull(this.runtime, "runtime"),
                    Objects.requireNonNull(this.lacks, "lacks"),
                    Objects.requireNonNull(this.id, "id"));
        }
    }
}
