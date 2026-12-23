package org.fuin.porelo.contracts.daemon.common;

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
 * What a task may call of one service or outside MCP server. Each member but service adds to the
 * grant, so one that names the service alone grants nothing. It is judged at each call, so a
 * pattern also covers what the service adds later.
 *
 * @param service A service the project file lists as signed, or an outside MCP server it names.
 * @param tools The tools by their exact names.
 * @param patterns Regular expressions for tools; each has to match the whole name.
 * @param access Every tool the service gives this access; write covers read too. A tool whose
 *     access is not known is never granted by it. An outside server's tools never have one Porelo
 *     trusts, so naming it there is refused as toolNotReleased.
 * @param resources Resources or prompts a task may use, by name, by pattern or both; without either
 *     it is none. A pattern is a regular expression that has to match the whole name.
 * @param prompts Resources or prompts a task may use, by name, by pattern or both; without either
 *     it is none. A pattern is a regular expression that has to match the whole name.
 * @param sampling Whether the server may ask the task's model for an answer. Absent means false.
 */
public record ToolGrant(
        String service,
        @Nullable List<String> tools,
        @Nullable List<String> patterns,
        @Nullable ToolAccess access,
        @Nullable GrantedNames resources,
        @Nullable GrantedNames prompts,
        @Nullable Boolean sampling)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<ToolGrant> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String service = members_.required("service", Shapes.TEXT);
                        final List<String> tools =
                                members_.optional("tools", Shapes.list(Shapes.TEXT));
                        final List<String> patterns =
                                members_.optional("patterns", Shapes.list(Shapes.TEXT));
                        final ToolAccess access =
                                members_.optional("access", Shapes.word(ToolAccess::of));
                        final GrantedNames resources =
                                members_.optional("resources", GrantedNames.SHAPE);
                        final GrantedNames prompts =
                                members_.optional("prompts", GrantedNames.SHAPE);
                        final Boolean sampling = members_.optional("sampling", Shapes.TRUTH);
                        if (!members_.sound() || service == null) {
                            return null;
                        }
                        return new ToolGrant(
                                service, tools, patterns, access, resources, prompts, sampling);
                    });

    /** Refuses a missing member and copies the lists. */
    public ToolGrant {
        Objects.requireNonNull(service, "service");
        tools = tools == null ? null : List.copyOf(tools);
        patterns = patterns == null ? null : List.copyOf(patterns);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ToolGrant> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("service", this.service);
        if (this.tools != null) {
            document.put("tools", this.tools);
        }
        if (this.patterns != null) {
            document.put("patterns", this.patterns);
        }
        if (this.access != null) {
            document.put("access", this.access.text());
        }
        if (this.resources != null) {
            document.put("resources", this.resources.toDocument());
        }
        if (this.prompts != null) {
            document.put("prompts", this.prompts.toDocument());
        }
        if (this.sampling != null) {
            document.put("sampling", this.sampling);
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
        return new Builder()
                .service(this.service)
                .tools(this.tools)
                .patterns(this.patterns)
                .access(this.access)
                .resources(this.resources)
                .prompts(this.prompts)
                .sampling(this.sampling);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ToolGrant[service, tools, patterns, access, resources, prompts, sampling]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String service;
        private @Nullable List<String> tools;
        private @Nullable List<String> patterns;
        private @Nullable ToolAccess access;
        private @Nullable GrantedNames resources;
        private @Nullable GrantedNames prompts;
        private @Nullable Boolean sampling;

        private Builder() {}

        /**
         * Sets service.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder service(final String value) {
            this.service = value;
            return this;
        }

        /**
         * Sets tools.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder tools(final @Nullable List<String> value) {
            this.tools = value;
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
         * Sets resources.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder resources(final @Nullable GrantedNames value) {
            this.resources = value;
            return this;
        }

        /**
         * Sets prompts.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder prompts(final @Nullable GrantedNames value) {
            this.prompts = value;
            return this;
        }

        /**
         * Sets sampling.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder sampling(final @Nullable Boolean value) {
            this.sampling = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ToolGrant build() {
            return new ToolGrant(
                    Objects.requireNonNull(this.service, "service"),
                    this.tools,
                    this.patterns,
                    this.access,
                    this.resources,
                    this.prompts,
                    this.sampling);
        }
    }
}
