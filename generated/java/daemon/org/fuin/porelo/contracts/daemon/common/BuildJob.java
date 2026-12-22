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
 * One job of a build.
 *
 * @param name As the forge spells it, workflow and job: "Build / unit tests".
 * @param result What became of it, as the forge says it, lower case: "success" | "failure" |
 *     "cancelled" | "skipped" | ...; while it is not finished, its state: "queued" | "in_progress"
 *     | ... A client shows one it does not know as it comes.
 * @param log Its log's name in /porelo/files, the log's last 64 KiB: build-&lt;first 12 of
 *     commit&gt;-&lt;n&gt;.log, n counting from 1 in this list; empty when no log of it was
 *     delivered.
 * @param run The id of one of this build's runs; absent when the reader names none or an unknown
 *     run.
 * @param failedTests For a failed job, at most 50 failed tests as the runner names them, each one
 *     printable line of at most 200 code points. Absent when the reader names none.
 * @param url The forge's HTTPS job page, at most 2048 ASCII characters without spaces or user
 *     information; absent when the reader gives none of that form. Build status prints a page only
 *     on the repository upstream's host; it groups jobs under their run's trigger and id, lists
 *     unassigned jobs apart, and prints a failed job's tests instead of its log when tests are
 *     named.
 */
public record BuildJob(
        String name,
        String result,
        String log,
        @Nullable String run,
        @Nullable List<String> failedTests,
        @Nullable String url)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<BuildJob> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String name = members_.required("name", Shapes.TEXT);
                        final String result = members_.required("result", Shapes.TEXT);
                        final String log = members_.required("log", Shapes.TEXT);
                        final String run = members_.optional("run", Shapes.TEXT);
                        final List<String> failedTests =
                                members_.optional("failedTests", Shapes.list(Shapes.TEXT));
                        final String url = members_.optional("url", Shapes.TEXT);
                        if (!members_.sound() || name == null || result == null || log == null) {
                            return null;
                        }
                        return new BuildJob(name, result, log, run, failedTests, url);
                    });

    /** Refuses a missing member and copies the lists. */
    public BuildJob {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(result, "result");
        Objects.requireNonNull(log, "log");
        failedTests = failedTests == null ? null : List.copyOf(failedTests);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<BuildJob> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("name", this.name);
        document.put("result", this.result);
        document.put("log", this.log);
        if (this.run != null) {
            document.put("run", this.run);
        }
        if (this.failedTests != null) {
            document.put("failedTests", this.failedTests);
        }
        if (this.url != null) {
            document.put("url", this.url);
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
                .result(this.result)
                .log(this.log)
                .run(this.run)
                .failedTests(this.failedTests)
                .url(this.url);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "BuildJob[name, result, log, run, failedTests, url]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String name;
        private @Nullable String result;
        private @Nullable String log;
        private @Nullable String run;
        private @Nullable List<String> failedTests;
        private @Nullable String url;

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
         * Sets result.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder result(final String value) {
            this.result = value;
            return this;
        }

        /**
         * Sets log.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder log(final String value) {
            this.log = value;
            return this;
        }

        /**
         * Sets run.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder run(final @Nullable String value) {
            this.run = value;
            return this;
        }

        /**
         * Sets failedTests.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder failedTests(final @Nullable List<String> value) {
            this.failedTests = value;
            return this;
        }

        /**
         * Sets url.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder url(final @Nullable String value) {
            this.url = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public BuildJob build() {
            return new BuildJob(
                    Objects.requireNonNull(this.name, "name"),
                    Objects.requireNonNull(this.result, "result"),
                    Objects.requireNonNull(this.log, "log"),
                    this.run,
                    this.failedTests,
                    this.url);
        }
    }
}
