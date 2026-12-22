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
 * One repository of a project, and the state that belongs to it rather than to the project.
 *
 * <p>A project is a unit of work over one or more repositories and a task works on exactly one of
 * them, so each of these has its own mirror, its own review branch and its own distance from its
 * own upstream. A screen that showed one of each per PROJECT would be showing one repository's
 * numbers against all of them.
 *
 * @param name What Start and the gate methods take as 'repository'.
 * @param own Whether this is the project's own repository - where project.yml and what the project
 *     is run by live. Reported rather than left to be worked out by comparing this to the project's
 *     name.
 * @param upstream Where approved work goes, or "" when it has none. A repository without an
 *     upstream is one whose work stays on this machine, which is a legitimate state.
 * @param mirror The bare mirror on this machine, or "" when it has never been used.
 * @param pending Pushes waiting for review in that mirror. The project's own 'pending' is the sum
 *     of these.
 * @param behind Commits this repository's upstream has that its mirror does not. MEANINGLESS unless
 *     behindReason is MEASURED, exactly as on the project. Never render it without behindMeasured.
 * @param behindMeasured When 'behind' was measured, RFC 3339. "" when it never was.
 * @param behindReason Why 'behind' is what it is. Same values as the project's.
 * @param behindDetail The member behindDetail.
 * @param ahead Commits the host forge's copy of this repository has that its central forge lacks,
 *     as the host last answered: the commits for 'central' ahead, 0 for up-to-date. Absent where no
 *     answer gave a number, which is NOT 0: 0 says nothing waits to reach central. Absent off a
 *     host.
 * @param aheadMeasured When 'ahead' was answered, RFC 3339; absent with it. A later answer that was
 *     refused keeps both as they were.
 * @param central How the host forge's copy stands against central, as the host last said:
 *     up-to-date, ahead, moved-on (central has commits the copy lacks, and the copy none central
 *     lacks, or which is not known), diverged (each holds commits the other lacks: a task merges
 *     central/main), cannot-say or no-central. cannot-say is also what Porelo records when the
 *     host's answer was refused or could not be asked. New values may appear. Absent off a host,
 *     before the host's first answer, and where carriedHere is not true; ahead, aheadMeasured and
 *     centralWhy with it.
 * @param centralWhy Why 'central' is cannot-say, one line: the host's own (no-read-key,
 *     unreachable, no-central-main, local) or Porelo's (host-answer-refused: &lt;field/value&gt;,
 *     host-command-failed). Absent otherwise.
 * @param carriedHere Whether this machine, a host of the project, carries this repository: the
 *     host's file names it or carries the project whole, and its forge keeps a copy. A start on one
 *     it does not carry is refused. Absent on a machine that is no host of the project.
 * @param hostState The project's hostState/hostWhy while it waits or cannot be read. Otherwise the
 *     repository's own progress when published: taken, waiting, not-carried, held or no-central; a
 *     legacy project progress without repository progress uses carried. Unknown states refuse the
 *     whole publication. Placement is always necessary: host progress can only withhold
 *     carriedHere, never grant it.
 * @param hostWhy The member hostWhy.
 * @param tasks The project's tasks on this repository, running or stopped; a task naming no
 *     repository counts on the project's own. A task of a repository the file no longer names
 *     counts on the project alone.
 * @param running How many of those are up.
 * @param egress Everything a task on this repository may reach, each saying which block granted it:
 *     always the project's, since what a task may reach is the project's alone.
 * @param limits What a task on this repository may consume, and where each key came from: always
 *     the project.
 * @param agent The agent the project file names for this repository, by the name Agents reports; ""
 *     when it names none. Start takes it when its own 'agent' is omitted. Whether it is installed
 *     here is CanStart's question.
 * @param nickname The nickname the project file gives this repository's agent, or "" when it gives
 *     none.
 * @param goesBy The name this repository's agent goes by in a conversation and on its commits:
 *     "Agent &lt;nickname&gt;", or "Agent &lt;Name&gt;", capitalized, without one. Show it as it
 *     is; never build it.
 * @param keptHere Whether it is a checkout Porelo made for the project on this machine, which no
 *     project file names and no other machine offers. Absent when it is not.
 * @param subtrees With keptHere: the repositories it holds, as Subtrees answers them, their
 *     addresses not asked: moved is absent.
 */
public record Repository(
        String name,
        boolean own,
        String upstream,
        String mirror,
        long pending,
        long behind,
        String behindMeasured,
        String behindReason,
        String behindDetail,
        @Nullable Long ahead,
        @Nullable String aheadMeasured,
        @Nullable String central,
        @Nullable String centralWhy,
        @Nullable Boolean carriedHere,
        @Nullable String hostState,
        @Nullable String hostWhy,
        long tasks,
        long running,
        List<Grant> egress,
        ResolvedLimits limits,
        String agent,
        String nickname,
        String goesBy,
        @Nullable Boolean keptHere,
        @Nullable List<Subtree> subtrees)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<Repository> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String name = members_.required("name", Shapes.TEXT);
                        final Boolean own = members_.required("own", Shapes.TRUTH);
                        final String upstream = members_.required("upstream", Shapes.TEXT);
                        final String mirror = members_.required("mirror", Shapes.TEXT);
                        final Long pending = members_.required("pending", Shapes.WHOLE);
                        final Long behind = members_.required("behind", Shapes.WHOLE);
                        final String behindMeasured =
                                members_.required("behindMeasured", Shapes.TEXT);
                        final String behindReason = members_.required("behindReason", Shapes.TEXT);
                        final String behindDetail = members_.required("behindDetail", Shapes.TEXT);
                        final Long ahead = members_.optional("ahead", Shapes.WHOLE);
                        final String aheadMeasured =
                                members_.optional("aheadMeasured", Shapes.TEXT);
                        final String central = members_.optional("central", Shapes.TEXT);
                        final String centralWhy = members_.optional("centralWhy", Shapes.TEXT);
                        final Boolean carriedHere = members_.optional("carriedHere", Shapes.TRUTH);
                        final String hostState = members_.optional("hostState", Shapes.TEXT);
                        final String hostWhy = members_.optional("hostWhy", Shapes.TEXT);
                        final Long tasks = members_.required("tasks", Shapes.WHOLE);
                        final Long running = members_.required("running", Shapes.WHOLE);
                        final List<Grant> egress =
                                members_.required("egress", Shapes.list(Grant.SHAPE));
                        final ResolvedLimits limits =
                                members_.required("limits", ResolvedLimits.SHAPE);
                        final String agent = members_.required("agent", Shapes.TEXT);
                        final String nickname = members_.required("nickname", Shapes.TEXT);
                        final String goesBy = members_.required("goesBy", Shapes.TEXT);
                        final Boolean keptHere = members_.optional("keptHere", Shapes.TRUTH);
                        final List<Subtree> subtrees =
                                members_.optional("subtrees", Shapes.list(Subtree.SHAPE));
                        if (!members_.sound()
                                || name == null
                                || own == null
                                || upstream == null
                                || mirror == null
                                || pending == null
                                || behind == null
                                || behindMeasured == null
                                || behindReason == null
                                || behindDetail == null
                                || tasks == null
                                || running == null
                                || egress == null
                                || limits == null
                                || agent == null
                                || nickname == null
                                || goesBy == null) {
                            return null;
                        }
                        return new Repository(
                                name,
                                own,
                                upstream,
                                mirror,
                                pending,
                                behind,
                                behindMeasured,
                                behindReason,
                                behindDetail,
                                ahead,
                                aheadMeasured,
                                central,
                                centralWhy,
                                carriedHere,
                                hostState,
                                hostWhy,
                                tasks,
                                running,
                                egress,
                                limits,
                                agent,
                                nickname,
                                goesBy,
                                keptHere,
                                subtrees);
                    });

    /** Refuses a missing member and copies the lists. */
    public Repository {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(upstream, "upstream");
        Objects.requireNonNull(mirror, "mirror");
        Objects.requireNonNull(behindMeasured, "behindMeasured");
        Objects.requireNonNull(behindReason, "behindReason");
        Objects.requireNonNull(behindDetail, "behindDetail");
        egress = List.copyOf(egress);
        Objects.requireNonNull(limits, "limits");
        Objects.requireNonNull(agent, "agent");
        Objects.requireNonNull(nickname, "nickname");
        Objects.requireNonNull(goesBy, "goesBy");
        subtrees = subtrees == null ? null : List.copyOf(subtrees);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<Repository> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("name", this.name);
        document.put("own", this.own);
        document.put("upstream", this.upstream);
        document.put("mirror", this.mirror);
        document.put("pending", this.pending);
        document.put("behind", this.behind);
        document.put("behindMeasured", this.behindMeasured);
        document.put("behindReason", this.behindReason);
        document.put("behindDetail", this.behindDetail);
        if (this.ahead != null) {
            document.put("ahead", this.ahead);
        }
        if (this.aheadMeasured != null) {
            document.put("aheadMeasured", this.aheadMeasured);
        }
        if (this.central != null) {
            document.put("central", this.central);
        }
        if (this.centralWhy != null) {
            document.put("centralWhy", this.centralWhy);
        }
        if (this.carriedHere != null) {
            document.put("carriedHere", this.carriedHere);
        }
        if (this.hostState != null) {
            document.put("hostState", this.hostState);
        }
        if (this.hostWhy != null) {
            document.put("hostWhy", this.hostWhy);
        }
        document.put("tasks", this.tasks);
        document.put("running", this.running);
        document.put("egress", Shapes.each(this.egress, each1 -> each1.toDocument()));
        document.put("limits", this.limits.toDocument());
        document.put("agent", this.agent);
        document.put("nickname", this.nickname);
        document.put("goesBy", this.goesBy);
        if (this.keptHere != null) {
            document.put("keptHere", this.keptHere);
        }
        if (this.subtrees != null) {
            document.put("subtrees", Shapes.each(this.subtrees, each1 -> each1.toDocument()));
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
                .own(this.own)
                .upstream(this.upstream)
                .mirror(this.mirror)
                .pending(this.pending)
                .behind(this.behind)
                .behindMeasured(this.behindMeasured)
                .behindReason(this.behindReason)
                .behindDetail(this.behindDetail)
                .ahead(this.ahead)
                .aheadMeasured(this.aheadMeasured)
                .central(this.central)
                .centralWhy(this.centralWhy)
                .carriedHere(this.carriedHere)
                .hostState(this.hostState)
                .hostWhy(this.hostWhy)
                .tasks(this.tasks)
                .running(this.running)
                .egress(this.egress)
                .limits(this.limits)
                .agent(this.agent)
                .nickname(this.nickname)
                .goesBy(this.goesBy)
                .keptHere(this.keptHere)
                .subtrees(this.subtrees);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "Repository[name, own, upstream, mirror, pending, behind, behindMeasured,"
                   + " behindReason, behindDetail, ahead, aheadMeasured, central, centralWhy,"
                   + " carriedHere, hostState, hostWhy, tasks, running, egress, limits, agent,"
                   + " nickname, goesBy, keptHere, subtrees]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String name;
        private @Nullable Boolean own;
        private @Nullable String upstream;
        private @Nullable String mirror;
        private @Nullable Long pending;
        private @Nullable Long behind;
        private @Nullable String behindMeasured;
        private @Nullable String behindReason;
        private @Nullable String behindDetail;
        private @Nullable Long ahead;
        private @Nullable String aheadMeasured;
        private @Nullable String central;
        private @Nullable String centralWhy;
        private @Nullable Boolean carriedHere;
        private @Nullable String hostState;
        private @Nullable String hostWhy;
        private @Nullable Long tasks;
        private @Nullable Long running;
        private @Nullable List<Grant> egress;
        private @Nullable ResolvedLimits limits;
        private @Nullable String agent;
        private @Nullable String nickname;
        private @Nullable String goesBy;
        private @Nullable Boolean keptHere;
        private @Nullable List<Subtree> subtrees;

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
         * Sets own.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder own(final boolean value) {
            this.own = value;
            return this;
        }

        /**
         * Sets upstream.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder upstream(final String value) {
            this.upstream = value;
            return this;
        }

        /**
         * Sets mirror.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder mirror(final String value) {
            this.mirror = value;
            return this;
        }

        /**
         * Sets pending.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder pending(final long value) {
            this.pending = value;
            return this;
        }

        /**
         * Sets behind.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder behind(final long value) {
            this.behind = value;
            return this;
        }

        /**
         * Sets behindMeasured.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder behindMeasured(final String value) {
            this.behindMeasured = value;
            return this;
        }

        /**
         * Sets behindReason.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder behindReason(final String value) {
            this.behindReason = value;
            return this;
        }

        /**
         * Sets behindDetail.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder behindDetail(final String value) {
            this.behindDetail = value;
            return this;
        }

        /**
         * Sets ahead.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder ahead(final @Nullable Long value) {
            this.ahead = value;
            return this;
        }

        /**
         * Sets aheadMeasured.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder aheadMeasured(final @Nullable String value) {
            this.aheadMeasured = value;
            return this;
        }

        /**
         * Sets central.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder central(final @Nullable String value) {
            this.central = value;
            return this;
        }

        /**
         * Sets centralWhy.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder centralWhy(final @Nullable String value) {
            this.centralWhy = value;
            return this;
        }

        /**
         * Sets carriedHere.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder carriedHere(final @Nullable Boolean value) {
            this.carriedHere = value;
            return this;
        }

        /**
         * Sets hostState.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder hostState(final @Nullable String value) {
            this.hostState = value;
            return this;
        }

        /**
         * Sets hostWhy.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder hostWhy(final @Nullable String value) {
            this.hostWhy = value;
            return this;
        }

        /**
         * Sets tasks.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder tasks(final long value) {
            this.tasks = value;
            return this;
        }

        /**
         * Sets running.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder running(final long value) {
            this.running = value;
            return this;
        }

        /**
         * Sets egress.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder egress(final List<Grant> value) {
            this.egress = value;
            return this;
        }

        /**
         * Sets limits.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder limits(final ResolvedLimits value) {
            this.limits = value;
            return this;
        }

        /**
         * Sets agent.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder agent(final String value) {
            this.agent = value;
            return this;
        }

        /**
         * Sets nickname.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder nickname(final String value) {
            this.nickname = value;
            return this;
        }

        /**
         * Sets goesBy.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder goesBy(final String value) {
            this.goesBy = value;
            return this;
        }

        /**
         * Sets keptHere.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder keptHere(final @Nullable Boolean value) {
            this.keptHere = value;
            return this;
        }

        /**
         * Sets subtrees.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder subtrees(final @Nullable List<Subtree> value) {
            this.subtrees = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public Repository build() {
            return new Repository(
                    Objects.requireNonNull(this.name, "name"),
                    Objects.requireNonNull(this.own, "own"),
                    Objects.requireNonNull(this.upstream, "upstream"),
                    Objects.requireNonNull(this.mirror, "mirror"),
                    Objects.requireNonNull(this.pending, "pending"),
                    Objects.requireNonNull(this.behind, "behind"),
                    Objects.requireNonNull(this.behindMeasured, "behindMeasured"),
                    Objects.requireNonNull(this.behindReason, "behindReason"),
                    Objects.requireNonNull(this.behindDetail, "behindDetail"),
                    this.ahead,
                    this.aheadMeasured,
                    this.central,
                    this.centralWhy,
                    this.carriedHere,
                    this.hostState,
                    this.hostWhy,
                    Objects.requireNonNull(this.tasks, "tasks"),
                    Objects.requireNonNull(this.running, "running"),
                    Objects.requireNonNull(this.egress, "egress"),
                    Objects.requireNonNull(this.limits, "limits"),
                    Objects.requireNonNull(this.agent, "agent"),
                    Objects.requireNonNull(this.nickname, "nickname"),
                    Objects.requireNonNull(this.goesBy, "goesBy"),
                    this.keptHere,
                    this.subtrees);
        }
    }
}
