package org.fuin.porelo.contracts.adapter.ecosystem;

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
 * version it is not there, or may not be what was asked; the text says which. One tool in two
 * versions, such as two JDKs, is two entries with the same key. A package of the image is no tool.
 *
 * @param key For programs, an open list of words. package-manager is one the checkout asks for and
 *     no file names readably.
 * @param name For a person: "Node".
 * @param version The version a task gets, as a person calls it: for Java and GraalVM the release,
 *     "25", for any other the number chosen, "26.15.1". "" when none is known.
 * @param failure Why it is not set up, or why what was asked may not be met, for a person to read;
 *     "" when nothing is wrong. Detect says here that a version only Resolve can choose was not
 *     looked up.
 * @param asks What the project asks of it, one entry for each place that asks; empty when none
 *     does.
 * @param findings The keys of the findings in the same answer that set it up, so that Porelo knows
 *     which tool lost a value it does not take; empty when it needs none. A key stands for every
 *     finding that has it, since Porelo takes or leaves a value by its key.
 */
public record Tool(
        String key,
        String name,
        String version,
        String failure,
        List<ToolAsk> asks,
        List<String> findings)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<Tool> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String key = members_.required("key", Shapes.TEXT);
                        final String name = members_.required("name", Shapes.TEXT);
                        final String version = members_.required("version", Shapes.TEXT);
                        final String failure = members_.required("failure", Shapes.TEXT);
                        final List<ToolAsk> asks =
                                members_.required("asks", Shapes.list(ToolAsk.SHAPE));
                        final List<String> findings =
                                members_.required("findings", Shapes.list(Shapes.TEXT));
                        if (!members_.sound()
                                || key == null
                                || name == null
                                || version == null
                                || failure == null
                                || asks == null
                                || findings == null) {
                            return null;
                        }
                        return new Tool(key, name, version, failure, asks, findings);
                    });

    /** Refuses a missing member and copies the lists. */
    public Tool {
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(version, "version");
        Objects.requireNonNull(failure, "failure");
        asks = List.copyOf(asks);
        findings = List.copyOf(findings);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<Tool> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("key", this.key);
        document.put("name", this.name);
        document.put("version", this.version);
        document.put("failure", this.failure);
        document.put("asks", Shapes.each(this.asks, each1 -> each1.toDocument()));
        document.put("findings", this.findings);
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
                .asks(this.asks)
                .findings(this.findings);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "Tool[key, name, version, failure, asks, findings]";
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
        private @Nullable List<ToolAsk> asks;
        private @Nullable List<String> findings;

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
         * @param value The value.
         * @return This builder.
         */
        public Builder version(final String value) {
            this.version = value;
            return this;
        }

        /**
         * Sets failure.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder failure(final String value) {
            this.failure = value;
            return this;
        }

        /**
         * Sets asks.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder asks(final List<ToolAsk> value) {
            this.asks = value;
            return this;
        }

        /**
         * Sets findings.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder findings(final List<String> value) {
            this.findings = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public Tool build() {
            return new Tool(
                    Objects.requireNonNull(this.key, "key"),
                    Objects.requireNonNull(this.name, "name"),
                    Objects.requireNonNull(this.version, "version"),
                    Objects.requireNonNull(this.failure, "failure"),
                    Objects.requireNonNull(this.asks, "asks"),
                    Objects.requireNonNull(this.findings, "findings"));
        }
    }
}
