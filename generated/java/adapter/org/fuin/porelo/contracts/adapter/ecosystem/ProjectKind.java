package org.fuin.porelo.contracts.adapter.ecosystem;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The kind of project an adapter recognized.
 *
 * @param key For programs, an open list of words. Adapters that mean the same kind give the same
 *     key, as Maven's and Gradle's both give java.
 * @param name For a person, without the word project: "Node".
 */
public record ProjectKind(String key, String name) implements WireRecord {

    /** How it is read. */
    public static final Shape<ProjectKind> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String key = members_.required("key", Shapes.TEXT);
                        final String name = members_.required("name", Shapes.TEXT);
                        if (!members_.sound() || key == null || name == null) {
                            return null;
                        }
                        return new ProjectKind(key, name);
                    });

    /** Refuses a missing member and copies the lists. */
    public ProjectKind {
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(name, "name");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ProjectKind> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("key", this.key);
        document.put("name", this.name);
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
        return new Builder().key(this.key).name(this.name);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ProjectKind[key, name]";
    }

    /** The words {@code key} has today; a reader passes over one it does not know. */
    public static final class KeyWords {
        /** node. */
        public static final String NODE = "node";

        /** java. */
        public static final String JAVA = "java";

        /** python. */
        public static final String PYTHON = "python";

        /** flutter. */
        public static final String FLUTTER = "flutter";

        /** dart. */
        public static final String DART = "dart";

        private KeyWords() {
            throw new UnsupportedOperationException("Utility class");
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String key;
        private @Nullable String name;

        private Builder() {}

        /**
         * Sets key.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder key(final String value) {
            this.key = value;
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
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ProjectKind build() {
            return new ProjectKind(
                    Objects.requireNonNull(this.key, "key"),
                    Objects.requireNonNull(this.name, "name"));
        }
    }
}
