package org.fuin.porelo.contracts.adapter.build;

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
 * One job of a build: the smallest unit the forge reports its own result and its own log for - on
 * GitHub and GitLab a job, on Bitbucket a step, on Jenkins a stage with a log of its own or else
 * the whole build. Its name as the forge spells it, "&lt;workflow or pipeline&gt; / &lt;job&gt;";
 * what became of it in lower case, or its state while it is not finished; and the last 64 KiB of
 * its log in base64, absent when none is handed over - less when more than 32 logs share the 2 MiB
 * a build carries in all, each keeping an equal share of its end. A log is always the job's plain
 * text: a reader whose forge sends an archive or splits a job into step files unpacks it and joins
 * the steps in their order, one header line each, before it takes the end. run is the id of the run
 * the job belongs to, one of the build's Run.id; a job of a workflow built twice is listed under
 * each run, and a run naming no run of the build is dropped. failedTests, for a failed job, the
 * tests that failed as the runner names them ("&lt;class&gt;.&lt;method&gt;"), at most 50, absent
 * when the log names none, never guessed; url the forge's page of the job, an https address of at
 * most 2048 characters, so a status can point to the whole log. Each of the three is absent from a
 * reader from before; Porelo keeps a test name to one line of at most 200 characters, and an url
 * only in that form.
 *
 * @param name The member name.
 * @param result The member result.
 * @param log The member log.
 * @param run The member run.
 * @param failedTests The member failedTests.
 * @param url The member url.
 */
public record Job(
        String name,
        String result,
        @Nullable String log,
        @Nullable String run,
        @Nullable List<String> failedTests,
        @Nullable String url)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<Job> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String name = members_.required("name", Shapes.TEXT);
                        final String result = members_.required("result", Shapes.TEXT);
                        final String log = members_.optional("log", Shapes.TEXT);
                        final String run = members_.optional("run", Shapes.TEXT);
                        final List<String> failedTests =
                                members_.optional("failedTests", Shapes.list(Shapes.TEXT));
                        final String url = members_.optional("url", Shapes.TEXT);
                        if (!members_.sound() || name == null || result == null) {
                            return null;
                        }
                        return new Job(name, result, log, run, failedTests, url);
                    });

    /** Refuses a missing member and copies the lists. */
    public Job {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(result, "result");
        failedTests = failedTests == null ? null : List.copyOf(failedTests);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<Job> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("name", this.name);
        document.put("result", this.result);
        if (this.log != null) {
            document.put("log", this.log);
        }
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
        return "Job[name, result, log, run, failedTests, url]";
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
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder log(final @Nullable String value) {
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
        public Job build() {
            return new Job(
                    Objects.requireNonNull(this.name, "name"),
                    Objects.requireNonNull(this.result, "result"),
                    this.log,
                    this.run,
                    this.failedTests,
                    this.url);
        }
    }
}
