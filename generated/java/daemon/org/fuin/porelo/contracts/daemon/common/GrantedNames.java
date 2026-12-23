package org.fuin.porelo.contracts.daemon.common;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * Resources or prompts a task may use, by name, by pattern or both; without either it is none. A
 * pattern is a regular expression that has to match the whole name.
 *
 * @param names The member names.
 * @param patterns The member patterns.
 */
public record GrantedNames(@Nullable List<String> names, @Nullable List<String> patterns)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<GrantedNames> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<String> names =
                                members_.optional("names", Shapes.list(Shapes.TEXT));
                        final List<String> patterns =
                                members_.optional("patterns", Shapes.list(Shapes.TEXT));
                        if (!members_.sound()) {
                            return null;
                        }
                        return new GrantedNames(names, patterns);
                    });

    /** Refuses a missing member and copies the lists. */
    public GrantedNames {
        names = names == null ? null : List.copyOf(names);
        patterns = patterns == null ? null : List.copyOf(patterns);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<GrantedNames> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        if (this.names != null) {
            document.put("names", this.names);
        }
        if (this.patterns != null) {
            document.put("patterns", this.patterns);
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
        return new Builder().names(this.names).patterns(this.patterns);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "GrantedNames[names, patterns]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<String> names;
        private @Nullable List<String> patterns;

        private Builder() {}

        /**
         * Sets names.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder names(final @Nullable List<String> value) {
            this.names = value;
            return this;
        }

        /**
         * Sets patterns.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder patterns(final @Nullable List<String> value) {
            this.patterns = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public GrantedNames build() {
            return new GrantedNames(this.names, this.patterns);
        }
    }
}
