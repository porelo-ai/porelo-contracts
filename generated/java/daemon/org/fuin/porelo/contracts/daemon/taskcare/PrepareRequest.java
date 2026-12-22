package org.fuin.porelo.contracts.daemon.taskcare;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The request of Prepare.
 *
 * @param project The name of a project, or the absolute path of its file as Projects reports it,
 *     which answers for that name. An organization's project is read anew as a start reads it, with
 *     a start's refusals in detail under FAILED. A path this machine does not report is
 *     NO_SUCH_PROJECT.
 * @param agent Whose tooling to install. Omit when only one agent is installed. An image with no
 *     agent is a real thing to want - it is what somebody working in the container by hand needs -
 *     so this is not refused when no agent is found.
 * @param rebuild CACHED, AGENT or EVERYTHING. Default CACHED. CACHED is not "skip the build": the
 *     build runs and podman's cache decides layer by layer, so an edited project file rebuilds what
 *     it changed and nothing else. It is what every task start already does. AGENT replaces the
 *     agent's tooling and keeps the base image and its packages. There is no podman flag for
 *     "rebuild from here" - it works by changing a build argument placed where the agent's layers
 *     begin, which invalidates the cache from that line down. So it is real, and it is a mechanism
 *     rather than a switch. EVERYTHING discards the base image's packages too, which means
 *     downloading them again.
 * @param dryRun Says what it would do and does nothing.
 */
public record PrepareRequest(
        String project, @Nullable String agent, @Nullable String rebuild, @Nullable Boolean dryRun)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<PrepareRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String project = members_.required("project", Shapes.TEXT);
                        final String agent = members_.optional("agent", Shapes.TEXT);
                        final String rebuild = members_.optional("rebuild", Shapes.TEXT);
                        final Boolean dryRun = members_.optional("dryRun", Shapes.TRUTH);
                        if (!members_.sound() || project == null) {
                            return null;
                        }
                        return new PrepareRequest(project, agent, rebuild, dryRun);
                    });

    /** Refuses a missing member and copies the lists. */
    public PrepareRequest {
        Objects.requireNonNull(project, "project");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PrepareRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("project", this.project);
        if (this.agent != null) {
            document.put("agent", this.agent);
        }
        if (this.rebuild != null) {
            document.put("rebuild", this.rebuild);
        }
        if (this.dryRun != null) {
            document.put("dryRun", this.dryRun);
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
                .project(this.project)
                .agent(this.agent)
                .rebuild(this.rebuild)
                .dryRun(this.dryRun);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PrepareRequest[project, agent, rebuild, dryRun]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String project;
        private @Nullable String agent;
        private @Nullable String rebuild;
        private @Nullable Boolean dryRun;

        private Builder() {}

        /**
         * Sets project.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder project(final String value) {
            this.project = value;
            return this;
        }

        /**
         * Sets agent.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder agent(final @Nullable String value) {
            this.agent = value;
            return this;
        }

        /**
         * Sets rebuild.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder rebuild(final @Nullable String value) {
            this.rebuild = value;
            return this;
        }

        /**
         * Sets dryRun.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder dryRun(final @Nullable Boolean value) {
            this.dryRun = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PrepareRequest build() {
            return new PrepareRequest(
                    Objects.requireNonNull(this.project, "project"),
                    this.agent,
                    this.rebuild,
                    this.dryRun);
        }
    }
}
