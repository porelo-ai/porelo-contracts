package org.fuin.porelo.contracts.daemon.setup;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * One thing that blocks the taking off. Which members it has, its kind says.
 *
 * @param kind - task: a task runs; `account`, `name`. - commits: commits wait for a release;
 *     `account`, `project`, `task`, `count`. - unpushed: commits in a checkout were never pushed;
 *     `account`, `project`, `count`. - used: another account still uses Porelo, and --only-account
 *     was not given; `account`. - membership: a person is still a member on an organization's
 *     server, other than as its host administrator alone; `account`. - project: a project's work is
 *     not at its central forge; `name`. - feature: somebody still holds a feature of the server;
 *     `name`. - login: an account that stays, named in `name`, cannot log in with a key, so nobody
 *     could reach the server afterwards. - session: the taking off was started from a login of an
 *     account that goes, and would end itself; `account`. - unanswered: a part could not say what
 *     it holds; `part`.
 * @param account The member account.
 * @param project The member project.
 * @param task The member task.
 * @param name The name of the task, the project, the feature or the account that cannot log in.
 * @param count How many commits; absent where that is not known, or where what waits is no commit.
 * @param part Who did not answer: `porelo-host`, or `account:` and the account's name.
 */
public record Blocking(
        String kind,
        @Nullable String account,
        @Nullable String project,
        @Nullable String task,
        @Nullable String name,
        @Nullable Long count,
        @Nullable String part)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<Blocking> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String kind = members_.required("kind", Shapes.TEXT);
                        final String account = members_.optional("account", Shapes.TEXT);
                        final String project = members_.optional("project", Shapes.TEXT);
                        final String task = members_.optional("task", Shapes.TEXT);
                        final String name = members_.optional("name", Shapes.TEXT);
                        final Long count = members_.optional("count", Shapes.WHOLE);
                        final String part = members_.optional("part", Shapes.TEXT);
                        if (!members_.sound() || kind == null) {
                            return null;
                        }
                        return new Blocking(kind, account, project, task, name, count, part);
                    });

    /** Refuses a missing member and copies the lists. */
    public Blocking {
        Objects.requireNonNull(kind, "kind");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<Blocking> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("kind", this.kind);
        if (this.account != null) {
            document.put("account", this.account);
        }
        if (this.project != null) {
            document.put("project", this.project);
        }
        if (this.task != null) {
            document.put("task", this.task);
        }
        if (this.name != null) {
            document.put("name", this.name);
        }
        if (this.count != null) {
            document.put("count", this.count);
        }
        if (this.part != null) {
            document.put("part", this.part);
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
                .kind(this.kind)
                .account(this.account)
                .project(this.project)
                .task(this.task)
                .name(this.name)
                .count(this.count)
                .part(this.part);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "Blocking[kind, account, project, task, name, count, part]";
    }

    /** The words {@code kind} has today; a reader passes over one it does not know. */
    public static final class KindWords {
        /** task. */
        public static final String TASK = "task";

        /** commits. */
        public static final String COMMITS = "commits";

        /** unpushed. */
        public static final String UNPUSHED = "unpushed";

        /** used. */
        public static final String USED = "used";

        /** membership. */
        public static final String MEMBERSHIP = "membership";

        /** project. */
        public static final String PROJECT = "project";

        /** feature. */
        public static final String FEATURE = "feature";

        /** login. */
        public static final String LOGIN = "login";

        /** session. */
        public static final String SESSION = "session";

        /** unanswered. */
        public static final String UNANSWERED = "unanswered";

        private KindWords() {
            throw new UnsupportedOperationException("Utility class");
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String kind;
        private @Nullable String account;
        private @Nullable String project;
        private @Nullable String task;
        private @Nullable String name;
        private @Nullable Long count;
        private @Nullable String part;

        private Builder() {}

        /**
         * Sets kind.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder kind(final String value) {
            this.kind = value;
            return this;
        }

        /**
         * Sets account.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder account(final @Nullable String value) {
            this.account = value;
            return this;
        }

        /**
         * Sets project.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder project(final @Nullable String value) {
            this.project = value;
            return this;
        }

        /**
         * Sets task.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder task(final @Nullable String value) {
            this.task = value;
            return this;
        }

        /**
         * Sets name.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder name(final @Nullable String value) {
            this.name = value;
            return this;
        }

        /**
         * Sets count.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder count(final @Nullable Long value) {
            this.count = value;
            return this;
        }

        /**
         * Sets part.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder part(final @Nullable String value) {
            this.part = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public Blocking build() {
            return new Blocking(
                    Objects.requireNonNull(this.kind, "kind"),
                    this.account,
                    this.project,
                    this.task,
                    this.name,
                    this.count,
                    this.part);
        }
    }
}
