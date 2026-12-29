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
 * The answer of FirstStart.
 *
 * @param outcome The member outcome.
 * @param found The member found.
 * @param hosts The member hosts.
 * @param marked The member marked.
 * @param file The member file.
 * @param fileName The member fileName.
 * @param project The member project.
 * @param hash The member hash.
 * @param notes The member notes.
 * @param kinds The kinds of project recognized, each key once, in the order the adapters are asked;
 *     empty when none was.
 * @param tools Every adapter's tools in that order. Those equal in key, version and failure are one
 *     entry, with the asks of all.
 * @param failures What went wrong and belongs to no tool, for a person to read, for any outcome: an
 *     adapter that is not used, failed or could not read, a lookup that failed, a file that could
 *     not be read, a value that is not taken.
 */
public record FirstStartAnswer(
        String outcome,
        List<Finding> found,
        List<String> hosts,
        List<String> marked,
        String file,
        String fileName,
        String project,
        String hash,
        List<String> notes,
        List<ProjectKind> kinds,
        List<FirstStartTool> tools,
        List<String> failures)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<FirstStartAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String outcome = members_.required("outcome", Shapes.TEXT);
                        final List<Finding> found =
                                members_.required("found", Shapes.list(Finding.SHAPE));
                        final List<String> hosts =
                                members_.required("hosts", Shapes.list(Shapes.TEXT));
                        final List<String> marked =
                                members_.required("marked", Shapes.list(Shapes.TEXT));
                        final String file = members_.required("file", Shapes.TEXT);
                        final String fileName = members_.required("fileName", Shapes.TEXT);
                        final String project = members_.required("project", Shapes.TEXT);
                        final String hash = members_.required("hash", Shapes.TEXT);
                        final List<String> notes =
                                members_.required("notes", Shapes.list(Shapes.TEXT));
                        final List<ProjectKind> kinds =
                                members_.required("kinds", Shapes.list(ProjectKind.SHAPE));
                        final List<FirstStartTool> tools =
                                members_.required("tools", Shapes.list(FirstStartTool.SHAPE));
                        final List<String> failures =
                                members_.required("failures", Shapes.list(Shapes.TEXT));
                        if (!members_.sound()
                                || outcome == null
                                || found == null
                                || hosts == null
                                || marked == null
                                || file == null
                                || fileName == null
                                || project == null
                                || hash == null
                                || notes == null
                                || kinds == null
                                || tools == null
                                || failures == null) {
                            return null;
                        }
                        return new FirstStartAnswer(
                                outcome, found, hosts, marked, file, fileName, project, hash, notes,
                                kinds, tools, failures);
                    });

    /** Refuses a missing member and copies the lists. */
    public FirstStartAnswer {
        Objects.requireNonNull(outcome, "outcome");
        found = List.copyOf(found);
        hosts = List.copyOf(hosts);
        marked = List.copyOf(marked);
        Objects.requireNonNull(file, "file");
        Objects.requireNonNull(fileName, "fileName");
        Objects.requireNonNull(project, "project");
        Objects.requireNonNull(hash, "hash");
        notes = List.copyOf(notes);
        kinds = List.copyOf(kinds);
        tools = List.copyOf(tools);
        failures = List.copyOf(failures);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<FirstStartAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("outcome", this.outcome);
        document.put("found", Shapes.each(this.found, each1 -> each1.toDocument()));
        document.put("hosts", this.hosts);
        document.put("marked", this.marked);
        document.put("file", this.file);
        document.put("fileName", this.fileName);
        document.put("project", this.project);
        document.put("hash", this.hash);
        document.put("notes", this.notes);
        document.put("kinds", Shapes.each(this.kinds, each1 -> each1.toDocument()));
        document.put("tools", Shapes.each(this.tools, each1 -> each1.toDocument()));
        document.put("failures", this.failures);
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
                .outcome(this.outcome)
                .found(this.found)
                .hosts(this.hosts)
                .marked(this.marked)
                .file(this.file)
                .fileName(this.fileName)
                .project(this.project)
                .hash(this.hash)
                .notes(this.notes)
                .kinds(this.kinds)
                .tools(this.tools)
                .failures(this.failures);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "FirstStartAnswer[outcome, found, hosts, marked, file, fileName, project, hash,"
                   + " notes, kinds, tools, failures]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String outcome;
        private @Nullable List<Finding> found;
        private @Nullable List<String> hosts;
        private @Nullable List<String> marked;
        private @Nullable String file;
        private @Nullable String fileName;
        private @Nullable String project;
        private @Nullable String hash;
        private @Nullable List<String> notes;
        private @Nullable List<ProjectKind> kinds;
        private @Nullable List<FirstStartTool> tools;
        private @Nullable List<String> failures;

        private Builder() {}

        /**
         * Sets outcome.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder outcome(final String value) {
            this.outcome = value;
            return this;
        }

        /**
         * Sets found.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder found(final List<Finding> value) {
            this.found = value;
            return this;
        }

        /**
         * Sets hosts.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder hosts(final List<String> value) {
            this.hosts = value;
            return this;
        }

        /**
         * Sets marked.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder marked(final List<String> value) {
            this.marked = value;
            return this;
        }

        /**
         * Sets file.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder file(final String value) {
            this.file = value;
            return this;
        }

        /**
         * Sets fileName.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder fileName(final String value) {
            this.fileName = value;
            return this;
        }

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
         * Sets hash.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder hash(final String value) {
            this.hash = value;
            return this;
        }

        /**
         * Sets notes.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder notes(final List<String> value) {
            this.notes = value;
            return this;
        }

        /**
         * Sets kinds.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder kinds(final List<ProjectKind> value) {
            this.kinds = value;
            return this;
        }

        /**
         * Sets tools.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder tools(final List<FirstStartTool> value) {
            this.tools = value;
            return this;
        }

        /**
         * Sets failures.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder failures(final List<String> value) {
            this.failures = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public FirstStartAnswer build() {
            return new FirstStartAnswer(
                    Objects.requireNonNull(this.outcome, "outcome"),
                    Objects.requireNonNull(this.found, "found"),
                    Objects.requireNonNull(this.hosts, "hosts"),
                    Objects.requireNonNull(this.marked, "marked"),
                    Objects.requireNonNull(this.file, "file"),
                    Objects.requireNonNull(this.fileName, "fileName"),
                    Objects.requireNonNull(this.project, "project"),
                    Objects.requireNonNull(this.hash, "hash"),
                    Objects.requireNonNull(this.notes, "notes"),
                    Objects.requireNonNull(this.kinds, "kinds"),
                    Objects.requireNonNull(this.tools, "tools"),
                    Objects.requireNonNull(this.failures, "failures"));
        }
    }
}
