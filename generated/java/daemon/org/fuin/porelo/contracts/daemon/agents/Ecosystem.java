package org.fuin.porelo.contracts.daemon.agents;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.fuin.porelo.contracts.daemon.common.AdapterServiceDescribed;
import org.fuin.porelo.contracts.daemon.common.Git;
import org.jspecify.annotations.Nullable;

/**
 * An installed ecosystem adapter, as its executable describes itself.
 *
 * @param name Its executable's file name, which is the ecosystem it serves.
 * @param executable Where it is installed.
 * @param adapter What it calls itself in its describe, which names the ecosystem it serves. Absent
 *     when it is refused.
 * @param services The services its describe names, each with its contract, version and functions.
 *     Absent when it is refused.
 * @param git Where it hosts git, when it does. Absent otherwise.
 * @param refusal Why it cannot be used, in words. Absent when it can.
 */
public record Ecosystem(
        String name,
        String executable,
        @Nullable String adapter,
        @Nullable List<AdapterServiceDescribed> services,
        @Nullable Git git,
        @Nullable String refusal)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<Ecosystem> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String name = members_.required("name", Shapes.TEXT);
                        final String executable = members_.required("executable", Shapes.TEXT);
                        final String adapter = members_.optional("adapter", Shapes.TEXT);
                        final List<AdapterServiceDescribed> services =
                                members_.optional(
                                        "services", Shapes.list(AdapterServiceDescribed.SHAPE));
                        final Git git = members_.optional("git", Git.SHAPE);
                        final String refusal = members_.optional("refusal", Shapes.TEXT);
                        if (!members_.sound() || name == null || executable == null) {
                            return null;
                        }
                        return new Ecosystem(name, executable, adapter, services, git, refusal);
                    });

    /** Refuses a missing member and copies the lists. */
    public Ecosystem {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(executable, "executable");
        services = services == null ? null : List.copyOf(services);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<Ecosystem> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("name", this.name);
        document.put("executable", this.executable);
        if (this.adapter != null) {
            document.put("adapter", this.adapter);
        }
        if (this.services != null) {
            document.put("services", Shapes.each(this.services, each1 -> each1.toDocument()));
        }
        if (this.git != null) {
            document.put("git", this.git.toDocument());
        }
        if (this.refusal != null) {
            document.put("refusal", this.refusal);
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
                .name(this.name)
                .executable(this.executable)
                .adapter(this.adapter)
                .services(this.services)
                .git(this.git)
                .refusal(this.refusal);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "Ecosystem[name, executable, adapter, services, git, refusal]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String name;
        private @Nullable String executable;
        private @Nullable String adapter;
        private @Nullable List<AdapterServiceDescribed> services;
        private @Nullable Git git;
        private @Nullable String refusal;

        private Builder() {}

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
         * Sets executable.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder executable(final String value) {
            this.executable = value;
            return this;
        }

        /**
         * Sets adapter.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder adapter(final @Nullable String value) {
            this.adapter = value;
            return this;
        }

        /**
         * Sets services.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder services(final @Nullable List<AdapterServiceDescribed> value) {
            this.services = value;
            return this;
        }

        /**
         * Sets git.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder git(final @Nullable Git value) {
            this.git = value;
            return this;
        }

        /**
         * Sets refusal.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder refusal(final @Nullable String value) {
            this.refusal = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public Ecosystem build() {
            return new Ecosystem(
                    Objects.requireNonNull(this.name, "name"),
                    Objects.requireNonNull(this.executable, "executable"),
                    this.adapter,
                    this.services,
                    this.git,
                    this.refusal);
        }
    }
}
