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
 * The request of Resolve.
 *
 * @param directory The member directory.
 * @param home The member home.
 * @param findings The member findings.
 * @param tools This adapter's own Detect tools, as findings are its findings, so that their asks
 *     need not be read again.
 */
public record ResolveRequest(
        String directory, String home, List<Finding> findings, List<Tool> tools)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<ResolveRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String directory = members_.required("directory", Shapes.TEXT);
                        final String home = members_.required("home", Shapes.TEXT);
                        final List<Finding> findings =
                                members_.required("findings", Shapes.list(Finding.SHAPE));
                        final List<Tool> tools =
                                members_.required("tools", Shapes.list(Tool.SHAPE));
                        if (!members_.sound()
                                || directory == null
                                || home == null
                                || findings == null
                                || tools == null) {
                            return null;
                        }
                        return new ResolveRequest(directory, home, findings, tools);
                    });

    /** Refuses a missing member and copies the lists. */
    public ResolveRequest {
        Objects.requireNonNull(directory, "directory");
        Objects.requireNonNull(home, "home");
        findings = List.copyOf(findings);
        tools = List.copyOf(tools);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ResolveRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("directory", this.directory);
        document.put("home", this.home);
        document.put("findings", Shapes.each(this.findings, each1 -> each1.toDocument()));
        document.put("tools", Shapes.each(this.tools, each1 -> each1.toDocument()));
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
                .directory(this.directory)
                .home(this.home)
                .findings(this.findings)
                .tools(this.tools);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ResolveRequest[directory, home, findings, tools]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String directory;
        private @Nullable String home;
        private @Nullable List<Finding> findings;
        private @Nullable List<Tool> tools;

        private Builder() {}

        /**
         * Sets directory.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder directory(final String value) {
            this.directory = value;
            return this;
        }

        /**
         * Sets home.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder home(final String value) {
            this.home = value;
            return this;
        }

        /**
         * Sets findings.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder findings(final List<Finding> value) {
            this.findings = value;
            return this;
        }

        /**
         * Sets tools.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder tools(final List<Tool> value) {
            this.tools = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ResolveRequest build() {
            return new ResolveRequest(
                    Objects.requireNonNull(this.directory, "directory"),
                    Objects.requireNonNull(this.home, "home"),
                    Objects.requireNonNull(this.findings, "findings"),
                    Objects.requireNonNull(this.tools, "tools"));
        }
    }
}
