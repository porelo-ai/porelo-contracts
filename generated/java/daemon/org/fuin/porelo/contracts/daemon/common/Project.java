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
 * A project this machine knows about.
 *
 * <p>Not something Porelo creates: a project is somebody's directory with a project.yml in it, and
 * this reports what has been seen of one rather than owning it.
 *
 * @param name Project name, as its file declares it.
 * @param securityClass offline, guarded or online. "" when no task has recorded one.
 * @param file Absolute path of its project.yml on the daemon's machine, which every gate method and
 *     Start take. "" when nothing recorded one, or when the recorded file is no longer there -
 *     reported absent rather than as a path nothing can read, so a call made with it cannot fail
 *     for a reason that looks like a fault in the daemon.
 * @param carried A host carries it for this person and it has no file here yet, so file is "".
 *     Nothing fetched it to say so. TakeProject brings the file, when the person acts on this row;
 *     false everywhere else, and once the file is here.
 * @param host The host the organization places it on, as this machine last read the organization;
 *     "" where it is placed on none. Absent where that is not known: no reading kept, one that
 *     cannot be read or that waits and does not name it, or a host that carries it and does not say
 *     its own name. Never read as none.
 * @param hostState The host's published project progress: pending, carried, taking,
 *     waiting-for-token, held or refused. cannot-say when the checked publication is unavailable or
 *     refused. Absent off a host and for a valid older publication without progress. A state other
 *     than carried withholds carrying.
 * @param hostWhy The host's explanation, or a bounded printable refusal naming the rejected
 *     field/value. Absent when there is no explanation. waiting-for-token needs the person's forge
 *     token once per new repository to install its read key and copy it; the host keeps no token.
 * @param hostTakingDone Completed copies in the current taking run. Absent in every other state and
 *     while counting.
 * @param hostTakingTotal Deduplicated repositories to copy in this taking run. Absent while
 *     counting or outside taking.
 * @param hostTakingSince UTC instant when this project's current taking run began. Absent outside
 *     taking.
 * @param hostFileError The project's host file and why it does not read. Absent when the file reads
 *     or this machine is no host of the project for this person; other projects remain listed when
 *     one file fails.
 * @param hostedHere Whether this machine is a host of the project for this person: true where the
 *     host's file for it is here, readable or not (hostFileError then says why not), false
 *     everywhere else. The one field that decides "this machine is the project's host"; never read
 *     that from hostState, which is also absent on a host for a valid older publication without
 *     progress.
 * @param mirror The gate's mirror for it. "" when it has never used the gate.
 * @param pending How many pushes are waiting for review in that mirror.
 * @param tasks How many of its tasks exist right now, running or stopped.
 * @param running How many of those are up. A project with none is the ordinary case - between
 *     tasks, or after one was stopped and can still be resumed - so both numbers are given rather
 *     than one being inferred from the other. This list is every project, not only the busy ones.
 * @param prepared Whether a task image for this project exists, so work can start here without
 *     building one first. That is the whole claim: it does NOT say the image still matches the
 *     project file as it stands now. A project that has never run answers false, which is a normal
 *     state and not a fault - it means the first task here will spend minutes building before
 *     anything happens.
 * @param lastUsed Latest recorded task start or message event of this project on this machine,
 *     ISO-8601 instant. "" when none can be read. Not a judgment that the project is unused.
 * @param repositories The repositories this project has, its own first. Never empty for a project
 *     whose file can be read: every project has its own repository. Empty means the file could not
 *     be read, which is NOT the same as a project with one repository - do not render it as one. A
 *     project 'carried' and not taken here yet has no file: its rows are the repositories the
 *     host's file names, each carriedHere and nothing measured; none where the host carries it
 *     whole. Objects rather than parallel lists of names, mirrors and counts: lists indexed
 *     together drift the moment one is built from a different source, and the drift is silent.
 * @param preparedState ABSENT, READY, STALE or UNKNOWN - what 'prepared' cannot say. STALE means an
 *     image exists and was built before the project file changed under it, so work would start in
 *     something the file no longer describes and nothing would mention it. That is the state this
 *     field exists for; a bool could only ever say whether something was there. UNKNOWN is an image
 *     that does not record what it was built from - built by an older Porelo, or belonging to a
 *     project whose file has moved. Not stale: nothing here knows either way, and reporting it as
 *     stale would send somebody rebuilding for no reason. Only the base image and the image snippet
 *     decide this. Egress, limits and the upstream change what a task may do rather than what it is
 *     built from, and counting them would call an image stale after an edit that could not have
 *     changed it - which teaches people to ignore the word.
 * @param behind Commits the upstream has that this project's mirror does not. MEANINGLESS unless
 *     behindReason is MEASURED - it is 0 for every other reason, and 0 there does not mean up to
 *     date. Never render this number without behindMeasured beside it.
 * @param behindMeasured When 'behind' was measured, RFC 3339. "" when it never was. Not optional
 *     decoration. The daemon measures on a timer, because a reply field that fetched would make
 *     this list occasionally take thirty seconds for reasons nothing on screen explains - so what
 *     you get is a number with an age, and the only thing worse than a stale answer is a stale
 *     answer that looks fresh.
 * @param behindReason Why 'behind' is what it is. New values may appear; render an unrecognised one
 *     rather than throwing, by the same rule as every other enumeration here. MEASURED the number
 *     is real, and behindMeasured says when it was taken NEVER_CHECKED nothing has looked yet. NOT
 *     the same as being up to date NO_UPSTREAM the mirror was created empty, so there is nothing to
 *     be behind OFFLINE the project reaches nothing by class, so asking would break that promise
 *     FAILED looking failed; behindDetail says what git said
 * @param behindDetail What went wrong, for FAILED. "" otherwise. Prose for a person - never parsed,
 *     and never rendered as a number.
 * @param credentials What project.yml names under 'credentials:': a vault entry's name to the
 *     destination it is for, which every task of the project holds. Names only, never a value.
 */
public record Project(
        String name,
        String securityClass,
        String file,
        boolean carried,
        @Nullable String host,
        @Nullable String hostState,
        @Nullable String hostWhy,
        @Nullable Long hostTakingDone,
        @Nullable Long hostTakingTotal,
        @Nullable String hostTakingSince,
        @Nullable String hostFileError,
        boolean hostedHere,
        String mirror,
        long pending,
        long tasks,
        long running,
        boolean prepared,
        String lastUsed,
        List<Repository> repositories,
        String preparedState,
        long behind,
        String behindMeasured,
        String behindReason,
        String behindDetail,
        Map<String, String> credentials)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<Project> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String name = members_.required("name", Shapes.TEXT);
                        final String securityClass =
                                members_.required("securityClass", Shapes.TEXT);
                        final String file = members_.required("file", Shapes.TEXT);
                        final Boolean carried = members_.required("carried", Shapes.TRUTH);
                        final String host = members_.optional("host", Shapes.TEXT);
                        final String hostState = members_.optional("hostState", Shapes.TEXT);
                        final String hostWhy = members_.optional("hostWhy", Shapes.TEXT);
                        final Long hostTakingDone =
                                members_.optional("hostTakingDone", Shapes.WHOLE);
                        final Long hostTakingTotal =
                                members_.optional("hostTakingTotal", Shapes.WHOLE);
                        final String hostTakingSince =
                                members_.optional("hostTakingSince", Shapes.TEXT);
                        final String hostFileError =
                                members_.optional("hostFileError", Shapes.TEXT);
                        final Boolean hostedHere = members_.required("hostedHere", Shapes.TRUTH);
                        final String mirror = members_.required("mirror", Shapes.TEXT);
                        final Long pending = members_.required("pending", Shapes.WHOLE);
                        final Long tasks = members_.required("tasks", Shapes.WHOLE);
                        final Long running = members_.required("running", Shapes.WHOLE);
                        final Boolean prepared = members_.required("prepared", Shapes.TRUTH);
                        final String lastUsed = members_.required("lastUsed", Shapes.TEXT);
                        final List<Repository> repositories =
                                members_.required("repositories", Shapes.list(Repository.SHAPE));
                        final String preparedState =
                                members_.required("preparedState", Shapes.TEXT);
                        final Long behind = members_.required("behind", Shapes.WHOLE);
                        final String behindMeasured =
                                members_.required("behindMeasured", Shapes.TEXT);
                        final String behindReason = members_.required("behindReason", Shapes.TEXT);
                        final String behindDetail = members_.required("behindDetail", Shapes.TEXT);
                        final Map<String, String> credentials =
                                members_.required("credentials", Shapes.map(Shapes.TEXT));
                        if (!members_.sound()
                                || name == null
                                || securityClass == null
                                || file == null
                                || carried == null
                                || hostedHere == null
                                || mirror == null
                                || pending == null
                                || tasks == null
                                || running == null
                                || prepared == null
                                || lastUsed == null
                                || repositories == null
                                || preparedState == null
                                || behind == null
                                || behindMeasured == null
                                || behindReason == null
                                || behindDetail == null
                                || credentials == null) {
                            return null;
                        }
                        return new Project(
                                name,
                                securityClass,
                                file,
                                carried,
                                host,
                                hostState,
                                hostWhy,
                                hostTakingDone,
                                hostTakingTotal,
                                hostTakingSince,
                                hostFileError,
                                hostedHere,
                                mirror,
                                pending,
                                tasks,
                                running,
                                prepared,
                                lastUsed,
                                repositories,
                                preparedState,
                                behind,
                                behindMeasured,
                                behindReason,
                                behindDetail,
                                credentials);
                    });

    /** Refuses a missing member and copies the lists. */
    public Project {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(securityClass, "securityClass");
        Objects.requireNonNull(file, "file");
        Objects.requireNonNull(mirror, "mirror");
        Objects.requireNonNull(lastUsed, "lastUsed");
        repositories = List.copyOf(repositories);
        Objects.requireNonNull(preparedState, "preparedState");
        Objects.requireNonNull(behindMeasured, "behindMeasured");
        Objects.requireNonNull(behindReason, "behindReason");
        Objects.requireNonNull(behindDetail, "behindDetail");
        credentials = Shapes.copy(credentials);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<Project> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("name", this.name);
        document.put("securityClass", this.securityClass);
        document.put("file", this.file);
        document.put("carried", this.carried);
        if (this.host != null) {
            document.put("host", this.host);
        }
        if (this.hostState != null) {
            document.put("hostState", this.hostState);
        }
        if (this.hostWhy != null) {
            document.put("hostWhy", this.hostWhy);
        }
        if (this.hostTakingDone != null) {
            document.put("hostTakingDone", this.hostTakingDone);
        }
        if (this.hostTakingTotal != null) {
            document.put("hostTakingTotal", this.hostTakingTotal);
        }
        if (this.hostTakingSince != null) {
            document.put("hostTakingSince", this.hostTakingSince);
        }
        if (this.hostFileError != null) {
            document.put("hostFileError", this.hostFileError);
        }
        document.put("hostedHere", this.hostedHere);
        document.put("mirror", this.mirror);
        document.put("pending", this.pending);
        document.put("tasks", this.tasks);
        document.put("running", this.running);
        document.put("prepared", this.prepared);
        document.put("lastUsed", this.lastUsed);
        document.put("repositories", Shapes.each(this.repositories, each1 -> each1.toDocument()));
        document.put("preparedState", this.preparedState);
        document.put("behind", this.behind);
        document.put("behindMeasured", this.behindMeasured);
        document.put("behindReason", this.behindReason);
        document.put("behindDetail", this.behindDetail);
        document.put("credentials", this.credentials);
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
                .securityClass(this.securityClass)
                .file(this.file)
                .carried(this.carried)
                .host(this.host)
                .hostState(this.hostState)
                .hostWhy(this.hostWhy)
                .hostTakingDone(this.hostTakingDone)
                .hostTakingTotal(this.hostTakingTotal)
                .hostTakingSince(this.hostTakingSince)
                .hostFileError(this.hostFileError)
                .hostedHere(this.hostedHere)
                .mirror(this.mirror)
                .pending(this.pending)
                .tasks(this.tasks)
                .running(this.running)
                .prepared(this.prepared)
                .lastUsed(this.lastUsed)
                .repositories(this.repositories)
                .preparedState(this.preparedState)
                .behind(this.behind)
                .behindMeasured(this.behindMeasured)
                .behindReason(this.behindReason)
                .behindDetail(this.behindDetail)
                .credentials(this.credentials);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "Project[name, securityClass, file, carried, host, hostState, hostWhy,"
                   + " hostTakingDone, hostTakingTotal, hostTakingSince, hostFileError, hostedHere,"
                   + " mirror, pending, tasks, running, prepared, lastUsed, repositories,"
                   + " preparedState, behind, behindMeasured, behindReason, behindDetail,"
                   + " credentials]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String name;
        private @Nullable String securityClass;
        private @Nullable String file;
        private @Nullable Boolean carried;
        private @Nullable String host;
        private @Nullable String hostState;
        private @Nullable String hostWhy;
        private @Nullable Long hostTakingDone;
        private @Nullable Long hostTakingTotal;
        private @Nullable String hostTakingSince;
        private @Nullable String hostFileError;
        private @Nullable Boolean hostedHere;
        private @Nullable String mirror;
        private @Nullable Long pending;
        private @Nullable Long tasks;
        private @Nullable Long running;
        private @Nullable Boolean prepared;
        private @Nullable String lastUsed;
        private @Nullable List<Repository> repositories;
        private @Nullable String preparedState;
        private @Nullable Long behind;
        private @Nullable String behindMeasured;
        private @Nullable String behindReason;
        private @Nullable String behindDetail;
        private @Nullable Map<String, String> credentials;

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
         * Sets securityClass.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder securityClass(final String value) {
            this.securityClass = value;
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
         * Sets carried.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder carried(final boolean value) {
            this.carried = value;
            return this;
        }

        /**
         * Sets host.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder host(final @Nullable String value) {
            this.host = value;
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
         * Sets hostTakingDone.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder hostTakingDone(final @Nullable Long value) {
            this.hostTakingDone = value;
            return this;
        }

        /**
         * Sets hostTakingTotal.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder hostTakingTotal(final @Nullable Long value) {
            this.hostTakingTotal = value;
            return this;
        }

        /**
         * Sets hostTakingSince.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder hostTakingSince(final @Nullable String value) {
            this.hostTakingSince = value;
            return this;
        }

        /**
         * Sets hostFileError.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder hostFileError(final @Nullable String value) {
            this.hostFileError = value;
            return this;
        }

        /**
         * Sets hostedHere.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder hostedHere(final boolean value) {
            this.hostedHere = value;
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
         * Sets prepared.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder prepared(final boolean value) {
            this.prepared = value;
            return this;
        }

        /**
         * Sets lastUsed.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder lastUsed(final String value) {
            this.lastUsed = value;
            return this;
        }

        /**
         * Sets repositories.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder repositories(final List<Repository> value) {
            this.repositories = value;
            return this;
        }

        /**
         * Sets preparedState.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder preparedState(final String value) {
            this.preparedState = value;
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
         * Sets credentials.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder credentials(final Map<String, String> value) {
            this.credentials = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public Project build() {
            return new Project(
                    Objects.requireNonNull(this.name, "name"),
                    Objects.requireNonNull(this.securityClass, "securityClass"),
                    Objects.requireNonNull(this.file, "file"),
                    Objects.requireNonNull(this.carried, "carried"),
                    this.host,
                    this.hostState,
                    this.hostWhy,
                    this.hostTakingDone,
                    this.hostTakingTotal,
                    this.hostTakingSince,
                    this.hostFileError,
                    Objects.requireNonNull(this.hostedHere, "hostedHere"),
                    Objects.requireNonNull(this.mirror, "mirror"),
                    Objects.requireNonNull(this.pending, "pending"),
                    Objects.requireNonNull(this.tasks, "tasks"),
                    Objects.requireNonNull(this.running, "running"),
                    Objects.requireNonNull(this.prepared, "prepared"),
                    Objects.requireNonNull(this.lastUsed, "lastUsed"),
                    Objects.requireNonNull(this.repositories, "repositories"),
                    Objects.requireNonNull(this.preparedState, "preparedState"),
                    Objects.requireNonNull(this.behind, "behind"),
                    Objects.requireNonNull(this.behindMeasured, "behindMeasured"),
                    Objects.requireNonNull(this.behindReason, "behindReason"),
                    Objects.requireNonNull(this.behindDetail, "behindDetail"),
                    Objects.requireNonNull(this.credentials, "credentials"));
        }
    }
}
