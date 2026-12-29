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
 * A tool the project needs in a task. failure alone says whether something is wrong, and version
 * alone which version the task gets; an unknown version is no failure by itself. Without a failure
 * the tool is there as asked, set up or fetched by the project's own wrapper: with a version that
 * one, without one in a version nobody chose and nothing asked for, as the npm inside Node's
 * archive. With a failure and a version it is there, otherwise than asked. With a failure and no
 * version it is not there, or may not be what was asked; the text says which.
 *
 * @param key For programs, an open list of words, as the contract Ecosystem's Tool has it.
 * @param name For a person: "Node".
 * @param version The version a task gets, as a person calls it: "25" for Java, "26.15.1" for Node.
 *     Absent when none is known.
 * @param failure Why it is not set up, or why what was asked may not be met, for a person to read.
 *     Absent when nothing is wrong.
 * @param asks What the project asks of it, one entry for each place that asks; empty when none
 *     does.
 */
public record FirstStartTool(
        String key,
        String name,
        @Nullable String version,
        @Nullable String failure,
        List<FirstStartAsk> asks)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<FirstStartTool> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String key = members_.required("key", Shapes.TEXT);
                        final String name = members_.required("name", Shapes.TEXT);
                        final String version = members_.optional("version", Shapes.TEXT);
                        final String failure = members_.optional("failure", Shapes.TEXT);
                        final List<FirstStartAsk> asks =
                                members_.required("asks", Shapes.list(FirstStartAsk.SHAPE));
                        if (!members_.sound() || key == null || name == null || asks == null) {
                            return null;
                        }
                        return new FirstStartTool(key, name, version, failure, asks);
                    });

    /** Refuses a missing member and copies the lists. */
    public FirstStartTool {
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(name, "name");
        asks = List.copyOf(asks);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<FirstStartTool> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("key", this.key);
        document.put("name", this.name);
        if (this.version != null) {
            document.put("version", this.version);
        }
        if (this.failure != null) {
            document.put("failure", this.failure);
        }
        document.put("asks", Shapes.each(this.asks, each1 -> each1.toDocument()));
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
                .key(this.key)
                .name(this.name)
                .version(this.version)
                .failure(this.failure)
                .asks(this.asks);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "FirstStartTool[key, name, version, failure, asks]";
    }

    /** The words {@code key} has today; a reader passes over one it does not know. */
    public static final class KeyWords {
        /** node. */
        public static final String NODE = "node";

        /** npm. */
        public static final String NPM = "npm";

        /** pnpm. */
        public static final String PNPM = "pnpm";

        /** yarn. */
        public static final String YARN = "yarn";

        /** nub. */
        public static final String NUB = "nub";

        /** bun. */
        public static final String BUN = "bun";

        /** package-manager. */
        public static final String PACKAGE_MANAGER = "package-manager";

        /** java. */
        public static final String JAVA = "java";

        /** graalvm. */
        public static final String GRAALVM = "graalvm";

        /** maven. */
        public static final String MAVEN = "maven";

        /** shfmt. */
        public static final String SHFMT = "shfmt";

        /** gradle. */
        public static final String GRADLE = "gradle";

        /** python. */
        public static final String PYTHON = "python";

        /** uv. */
        public static final String UV = "uv";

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
        private @Nullable String version;
        private @Nullable String failure;
        private @Nullable List<FirstStartAsk> asks;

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
         * Sets version.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder version(final @Nullable String value) {
            this.version = value;
            return this;
        }

        /**
         * Sets failure.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder failure(final @Nullable String value) {
            this.failure = value;
            return this;
        }

        /**
         * Sets asks.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder asks(final List<FirstStartAsk> value) {
            this.asks = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public FirstStartTool build() {
            return new FirstStartTool(
                    Objects.requireNonNull(this.key, "key"),
                    Objects.requireNonNull(this.name, "name"),
                    this.version,
                    this.failure,
                    Objects.requireNonNull(this.asks, "asks"));
        }
    }
}
