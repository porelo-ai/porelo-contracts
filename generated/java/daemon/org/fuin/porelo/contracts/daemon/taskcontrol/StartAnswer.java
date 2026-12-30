package org.fuin.porelo.contracts.daemon.taskcontrol;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.fuin.porelo.contracts.daemon.common.MadeCheckout;
import org.fuin.porelo.contracts.daemon.common.Subtree;
import org.jspecify.annotations.Nullable;

/**
 * The answer of Start.
 *
 * @param line One line of output. Set on every continuing reply unless steps: true was requested.
 * @param step One step, on a streamed reply only with steps: true. A reply carries line or step,
 *     never both.
 * @param certify What a certify: true start asks the person's computer to sign. Answer it by
 *     Certify. A reply carrying it carries nothing else.
 * @param steps Every step, on the final reply when not streamed. Absent when streamed.
 * @param container Container name of the started task. Set on the final reply, and only then.
 * @param baseBranch Starting branch and source, once settled; independent of the task forge branch.
 * @param baseSource CHECKOUT, FROM, PROJECT or DEFAULT; LANDED for a start with fromLanded, whose
 *     baseBranch is the branch the work landed on; PULL_REQUEST for one with goesOnIn, whose
 *     baseBranch is the pull request's branch.
 * @param baseCommit The full commit the task really started from, on the final reply of a start
 *     that made a task with a gate, with fromLanded or without. Absent where there is none, as in a
 *     repository that holds no commit yet.
 * @param baseBehind With baseCommit on a start with fromLanded: how many commits the upstream's
 *     main branch holds that the landed work lacks, asked of the upstream at this start. 0 says it
 *     lacks none. Nothing is refused or merged for it.
 * @param baseBehindWhy Why baseBehind is not known, in words: the upstream could not be asked, or
 *     the project is offline. Set in its place.
 * @param exitCode What the launch returned. 0 is success. Set on the final reply.
 * @param reason Why the start ended without a task, or without bringing back the task it named, as
 *     one word; set on the final reply of such a start and absent otherwise. It names the cause;
 *     action names what an interface may offer for it, and the typed errors stay as they are. Each
 *     word comes with one exit code, but "organization_refused", which comes with the
 *     organization's own: "wrong_use" (64): the options, names or values given cannot go together
 *     or are not allowed. "not_set_up" (69): this machine is not set up for tasks yet.
 *     "project_refused" (2): the project file cannot be read, or the project refuses the start.
 *     "central_behind" (69): a new task on a host needs central's newest main, and this copy is
 *     behind. "settings_refused" (64): the repository's own settings or its image cannot be used.
 *     "agent_refused" (2): the agent or provider asked for cannot run this start.
 *     "machine_unsupported" (69): podman, OpenSSH or the commit hooks are below what a task needs,
 *     or the runtime the project asks for cannot run a task here, as RUNTIME_UNAVAILABLE says; the
 *     output names it. "tool_settings_refused" (69): the tool repositories cannot be matched to a
 *     credential or set up. "name_taken" (64): another task already holds the container's name.
 *     "caller_key_used" (65): a task of the project has or had the caller's key, and none is made.
 *     "no_certified_key" (69): the project's stock holds no certified key of the start's purpose,
 *     and none is made. "not_released" (69): the stock's keys of the start's purpose are released
 *     for other repositories, and none is made. "leftover_not_deleted" (70): what an earlier start
 *     left under the name could not be deleted. "vault_locked" (69): the vault is shut and the
 *     start needs it open. "vault_needed" (77): the vault is shut and the task's messages or shell
 *     are not allowed without it. "sign_in_needed" (69): the agent's provider needs a sign-in
 *     first. "task_running" (65): the task is running, or its agent's run still goes.
 *     "task_kept_as_made" (64): the task was made another way than this start asks, and stays so.
 *     "task_of_another_project" (64): the task belongs to another project than the one named.
 *     "parts_broken" (64): what the task may do, as it recorded it, breaks a rule of Porelo's own.
 *     "rights_changed" (69): this start's parts or place are not the ones the task recorded.
 *     "last_run_not_kept" (70): what the task's last run left could not be kept.
 *     "last_run_just_ended" (75): the task's last run ended just now and how cannot be read yet.
 *     "run_place_not_reached" (69): the task's workspace could not be moved to where its run
 *     begins. "starts_held" (75): the account's unattended starts are held after a restart of the
 *     host; nothing was made. "memory_short" (75): too little of the memory the host gives each
 *     person is free for one more task, or for one brought back; nothing was made, and a later try
 *     can succeed. "task_predates_restart" (69): the machine restarted since the task ran, and it
 *     cannot come back. "helpers_not_up" (70): the task's helpers did not all come up.
 *     "online_refused" (64): the task cannot be online, as ONLINE_REFUSED says; nothing was made.
 *     "credential_refused" (69): a credential the task needs is missing, cannot be lent, or goes
 *     nowhere. "host_never_met" (69): this machine has never met the host the repository is at.
 *     "upstream_unreadable" (69): the repository's upstream cannot be read, and no mirror stands
 *     in. "agent_missing" (69): no agent is installed to attach to or to run the prompt.
 *     "agent_unavailable" (69): the task's agent cannot be chosen, asked or built.
 *     "sources_refused" (65): a repository of the task's checkout cannot take part; SourcesRefused
 *     says which and why. "checkout_refused" (64): the new checkout cannot be made at that place.
 *     "branch_taken" (64): another task of this machine works on the task's branch, or an online
 *     task may not take it, as BranchTaken says. "earlier_work" (65): earlier work under the task's
 *     name waits at its gate. "landed_moved" (65): the landed work fromLanded names is another
 *     commit than the one it pins; nothing was made. "pull_request_ended" (65): the pull request
 *     goesOnIn names is merged or closed; nothing was made. "pull_request_moved" (65): the branch
 *     of the pull request goesOnIn names is not at the head its forge answered; nothing was made.
 *     "secrets_found" (65): what the task would be given holds a secret. "gate_not_open" (69): the
 *     task needs its gate, and the gate did not open. "conversations_unreachable" (69): the task
 *     cannot take part in the conversation its start names. "nothing_to_read" (69): no repository
 *     the task was to read could be read. "host_refused" (65): the Porelo host refused the task.
 *     "host_unreachable" (69): the Porelo host's helper could not be run. "certification_refused"
 *     (65): the task would run without a certificate, and that is not allowed; for an online task
 *     also that the person's ssh agent holds no Ed25519 key, as SIGNING_KEY_MISSING says.
 *     "certificates_refused" (70): the certificates the task is handed cannot be read or placed.
 *     "broker_down" (70): the credential broker the task asked for did not come up. "mcp_missing"
 *     (69): the task's MCP endpoint needs something this machine does not have or reach.
 *     "mcp_failed" (70): the task's MCP endpoint did not come up. "profile_not_kept" (70): the
 *     session end chosen for the task cannot be recorded. "command_failed" (70): a command the
 *     start ran failed. "setup_failed" (70): a file or helper the task needs could not be set up.
 *     "start_failed" (70): the start failed for a reason no other word names. "no_prompt" (2): the
 *     task was started without a prompt, so its agent has nothing to run. "binary_refused" (70):
 *     the agent's binary in the task cannot be trusted or checked. "run_not_begun" (70): the run
 *     could not begin. "effort_gone" (64): the task was started with an effort its agent no longer
 *     takes. "container_gone" (69): the task's container is gone, so there is nothing to bring
 *     back. "network_block_open" (69): a probe from inside the task, as its agent's user, reached
 *     what the network block must keep out; no agent's session came up, and the output names what
 *     was reached. "network_block_unreadable" (69): a probe from inside the task could not show the
 *     network block holding; no agent's session came up, and the output says why.
 *     "egress_rules_differ" (70): the egress rules loaded in the task are not the ones Porelo
 *     prepared, or could not be compared with them; the task was stopped and kept, no agent's
 *     session came up, and the output names each difference. 'porelo doctor' checks the machine,
 *     and the task's hooks.log holds the same lines. "record_unreadable" (69): the task's record or
 *     the runtime's listing of it could not be read. "given_withheld" (65): the message filter
 *     withheld a given file; givenRefused names it. "given_unscreened" (69): a given file could not
 *     be screened: the filter could not judge it or could not be reached; givenRefused names it.
 *     "filter_being_taken_out" (75): the message filter is being taken out of this installation;
 *     nothing was made. "forge_being_taken_out" (75): this host's forge is being taken out; nothing
 *     was made. "gvisor_being_taken_out" (75): gVisor, which the project asks for, is being taken
 *     out of this machine; nothing was made. "conversation_being_taken_out" (75): a part of the
 *     installation the task's conversation needs is being taken out, so the task was not enrolled
 *     in it. "organization_refused" (64, 65, 66, 69, 70 or 78): the organization's project refused
 *     the start; the output names the organization's word. The command line's start also ends with
 *     these four, which this method never answers: "task_not_chosen" (75): the checkout already has
 *     tasks of the project and nobody said which to go into. "host_answer_unreadable" (69): a start
 *     on a host did not answer one started or refusal object alone. "host_not_certified" (65): the
 *     host asked for a certificate this machine does not give. "host_key_mismatch" (77): the host
 *     showed another ssh host key than the organization's card of it pins. "start_stopped" (70):
 *     StopStart ended the start. A client shows a word it does not know by itself; this list may
 *     grow.
 * @param givenRefused The name of the given file a screened start was refused for, on the final
 *     reply of a start whose reason is given_withheld or given_unscreened; absent otherwise. Never
 *     anything the file holds.
 * @param nameNote Set on the final reply when a start without task took the repository's name
 *     followed by a number because the name itself was held: "name my-first is held by the task
 *     my-first; this task is my-first-2". The holder is "the task &lt;name&gt;", "a container of
 *     that name" or "a start reserving it". Absent when the first name was free or the start named
 *     its task.
 * @param output Everything that was printed, for a caller that did not ask to stream. Empty when it
 *     did.
 * @param action What it did, or the refusal it answered with. Set on the final reply: CREATE,
 *     RESUME or RERUN for what it did; RUNNING, NEEDS_VAULT or PREDATES_RESTART for a refusal. A
 *     refusal is an ordinary reply, not an error, and carries container and exitCode like any other
 *     - the exit code is the refusal's. NEEDS_VAULT in particular arrives this way, so an interface
 *     can offer to unlock the vault rather than report a failure.
 * @param helpersStarted How many recorded helpers were started, and how many the task is recorded
 *     as having had. Fewer started than recorded is a partial start and an interface should say so.
 *     Absent when the task was created rather than resumed - 0 of 0 would claim an answer to a
 *     question nobody asked.
 * @param helpersRecorded The member helpersRecorded.
 * @param problems What went wrong per helper, for the ones that did not come back.
 * @param imageDrift Set when the image the container was built from has changed since it was
 *     created.
 * @param runLine One line the run itself wrote, as its agent shows it, on a streamed reply while
 *     this start's own run goes on: a start given a prompt, or one that runs an UNATTENDED task's
 *     agent again from its inbox without one (action RESUME or RERUN). Apart from line, which is
 *     Porelo's own. A caller that reads too slowly loses lines rather than holding the run; a last
 *     runLine then says how many, and Logs has them all.
 * @param result What this start's own run answered, on the final reply of a start that ran its
 *     agent, streamed or not - given a prompt, or an UNATTENDED task's run from its inbox without
 *     one: the record its agent declares as its last message, or else the run's last lines. At most
 *     16 KiB of UTF-8, cut at a code point. Absent when this call ran nothing: a refusal, a task
 *     found running, or a task that is not UNATTENDED brought back without a prompt.
 * @param resultKind ANSWER for the agent's own answer, LAST_LINES for the run's last lines in its
 *     stead.
 * @param resultCut Whether result was cut to fit.
 * @param checkoutMade The checkout this start made, on the final reply.
 * @param sources The sources the task works on, on the final reply; absent for a task on one
 *     repository without subtrees.
 */
public record StartAnswer(
        @Nullable String line,
        @Nullable StartStep step,
        @Nullable CertificateAsk certify,
        @Nullable List<StartStep> steps,
        @Nullable String container,
        @Nullable String baseBranch,
        @Nullable String baseSource,
        @Nullable String baseCommit,
        @Nullable Long baseBehind,
        @Nullable String baseBehindWhy,
        @Nullable Long exitCode,
        @Nullable String reason,
        @Nullable String givenRefused,
        @Nullable String nameNote,
        @Nullable List<String> output,
        @Nullable String action,
        @Nullable Long helpersStarted,
        @Nullable Long helpersRecorded,
        @Nullable List<String> problems,
        @Nullable String imageDrift,
        @Nullable String runLine,
        @Nullable String result,
        @Nullable String resultKind,
        @Nullable Boolean resultCut,
        @Nullable MadeCheckout checkoutMade,
        @Nullable List<Subtree> sources)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<StartAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String line = members_.optional("line", Shapes.TEXT);
                        final StartStep step = members_.optional("step", StartStep.SHAPE);
                        final CertificateAsk certify =
                                members_.optional("certify", CertificateAsk.SHAPE);
                        final List<StartStep> steps =
                                members_.optional("steps", Shapes.list(StartStep.SHAPE));
                        final String container = members_.optional("container", Shapes.TEXT);
                        final String baseBranch = members_.optional("baseBranch", Shapes.TEXT);
                        final String baseSource = members_.optional("baseSource", Shapes.TEXT);
                        final String baseCommit = members_.optional("baseCommit", Shapes.TEXT);
                        final Long baseBehind = members_.optional("baseBehind", Shapes.WHOLE);
                        final String baseBehindWhy =
                                members_.optional("baseBehindWhy", Shapes.TEXT);
                        final Long exitCode = members_.optional("exitCode", Shapes.WHOLE);
                        final String reason = members_.optional("reason", Shapes.TEXT);
                        final String givenRefused = members_.optional("givenRefused", Shapes.TEXT);
                        final String nameNote = members_.optional("nameNote", Shapes.TEXT);
                        final List<String> output =
                                members_.optional("output", Shapes.list(Shapes.TEXT));
                        final String action = members_.optional("action", Shapes.TEXT);
                        final Long helpersStarted =
                                members_.optional("helpersStarted", Shapes.WHOLE);
                        final Long helpersRecorded =
                                members_.optional("helpersRecorded", Shapes.WHOLE);
                        final List<String> problems =
                                members_.optional("problems", Shapes.list(Shapes.TEXT));
                        final String imageDrift = members_.optional("imageDrift", Shapes.TEXT);
                        final String runLine = members_.optional("runLine", Shapes.TEXT);
                        final String result = members_.optional("result", Shapes.TEXT);
                        final String resultKind = members_.optional("resultKind", Shapes.TEXT);
                        final Boolean resultCut = members_.optional("resultCut", Shapes.TRUTH);
                        final MadeCheckout checkoutMade =
                                members_.optional("checkoutMade", MadeCheckout.SHAPE);
                        final List<Subtree> sources =
                                members_.optional("sources", Shapes.list(Subtree.SHAPE));
                        if (!members_.sound()) {
                            return null;
                        }
                        return new StartAnswer(
                                line,
                                step,
                                certify,
                                steps,
                                container,
                                baseBranch,
                                baseSource,
                                baseCommit,
                                baseBehind,
                                baseBehindWhy,
                                exitCode,
                                reason,
                                givenRefused,
                                nameNote,
                                output,
                                action,
                                helpersStarted,
                                helpersRecorded,
                                problems,
                                imageDrift,
                                runLine,
                                result,
                                resultKind,
                                resultCut,
                                checkoutMade,
                                sources);
                    });

    /** Refuses a missing member and copies the lists. */
    public StartAnswer {
        steps = steps == null ? null : List.copyOf(steps);
        output = output == null ? null : List.copyOf(output);
        problems = problems == null ? null : List.copyOf(problems);
        sources = sources == null ? null : List.copyOf(sources);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<StartAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        if (this.line != null) {
            document.put("line", this.line);
        }
        if (this.step != null) {
            document.put("step", this.step.toDocument());
        }
        if (this.certify != null) {
            document.put("certify", this.certify.toDocument());
        }
        if (this.steps != null) {
            document.put("steps", Shapes.each(this.steps, each1 -> each1.toDocument()));
        }
        if (this.container != null) {
            document.put("container", this.container);
        }
        if (this.baseBranch != null) {
            document.put("baseBranch", this.baseBranch);
        }
        if (this.baseSource != null) {
            document.put("baseSource", this.baseSource);
        }
        if (this.baseCommit != null) {
            document.put("baseCommit", this.baseCommit);
        }
        if (this.baseBehind != null) {
            document.put("baseBehind", this.baseBehind);
        }
        if (this.baseBehindWhy != null) {
            document.put("baseBehindWhy", this.baseBehindWhy);
        }
        if (this.exitCode != null) {
            document.put("exitCode", this.exitCode);
        }
        if (this.reason != null) {
            document.put("reason", this.reason);
        }
        if (this.givenRefused != null) {
            document.put("givenRefused", this.givenRefused);
        }
        if (this.nameNote != null) {
            document.put("nameNote", this.nameNote);
        }
        if (this.output != null) {
            document.put("output", this.output);
        }
        if (this.action != null) {
            document.put("action", this.action);
        }
        if (this.helpersStarted != null) {
            document.put("helpersStarted", this.helpersStarted);
        }
        if (this.helpersRecorded != null) {
            document.put("helpersRecorded", this.helpersRecorded);
        }
        if (this.problems != null) {
            document.put("problems", this.problems);
        }
        if (this.imageDrift != null) {
            document.put("imageDrift", this.imageDrift);
        }
        if (this.runLine != null) {
            document.put("runLine", this.runLine);
        }
        if (this.result != null) {
            document.put("result", this.result);
        }
        if (this.resultKind != null) {
            document.put("resultKind", this.resultKind);
        }
        if (this.resultCut != null) {
            document.put("resultCut", this.resultCut);
        }
        if (this.checkoutMade != null) {
            document.put("checkoutMade", this.checkoutMade.toDocument());
        }
        if (this.sources != null) {
            document.put("sources", Shapes.each(this.sources, each1 -> each1.toDocument()));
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
                .line(this.line)
                .step(this.step)
                .certify(this.certify)
                .steps(this.steps)
                .container(this.container)
                .baseBranch(this.baseBranch)
                .baseSource(this.baseSource)
                .baseCommit(this.baseCommit)
                .baseBehind(this.baseBehind)
                .baseBehindWhy(this.baseBehindWhy)
                .exitCode(this.exitCode)
                .reason(this.reason)
                .givenRefused(this.givenRefused)
                .nameNote(this.nameNote)
                .output(this.output)
                .action(this.action)
                .helpersStarted(this.helpersStarted)
                .helpersRecorded(this.helpersRecorded)
                .problems(this.problems)
                .imageDrift(this.imageDrift)
                .runLine(this.runLine)
                .result(this.result)
                .resultKind(this.resultKind)
                .resultCut(this.resultCut)
                .checkoutMade(this.checkoutMade)
                .sources(this.sources);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "StartAnswer[line, step, certify, steps, container, baseBranch, baseSource,"
                   + " baseCommit, baseBehind, baseBehindWhy, exitCode, reason, givenRefused,"
                   + " nameNote, output, action, helpersStarted, helpersRecorded, problems,"
                   + " imageDrift, runLine, result, resultKind, resultCut, checkoutMade, sources]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String line;
        private @Nullable StartStep step;
        private @Nullable CertificateAsk certify;
        private @Nullable List<StartStep> steps;
        private @Nullable String container;
        private @Nullable String baseBranch;
        private @Nullable String baseSource;
        private @Nullable String baseCommit;
        private @Nullable Long baseBehind;
        private @Nullable String baseBehindWhy;
        private @Nullable Long exitCode;
        private @Nullable String reason;
        private @Nullable String givenRefused;
        private @Nullable String nameNote;
        private @Nullable List<String> output;
        private @Nullable String action;
        private @Nullable Long helpersStarted;
        private @Nullable Long helpersRecorded;
        private @Nullable List<String> problems;
        private @Nullable String imageDrift;
        private @Nullable String runLine;
        private @Nullable String result;
        private @Nullable String resultKind;
        private @Nullable Boolean resultCut;
        private @Nullable MadeCheckout checkoutMade;
        private @Nullable List<Subtree> sources;

        private Builder() {}

        /**
         * Sets line.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder line(final @Nullable String value) {
            this.line = value;
            return this;
        }

        /**
         * Sets step.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder step(final @Nullable StartStep value) {
            this.step = value;
            return this;
        }

        /**
         * Sets certify.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder certify(final @Nullable CertificateAsk value) {
            this.certify = value;
            return this;
        }

        /**
         * Sets steps.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder steps(final @Nullable List<StartStep> value) {
            this.steps = value;
            return this;
        }

        /**
         * Sets container.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder container(final @Nullable String value) {
            this.container = value;
            return this;
        }

        /**
         * Sets baseBranch.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder baseBranch(final @Nullable String value) {
            this.baseBranch = value;
            return this;
        }

        /**
         * Sets baseSource.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder baseSource(final @Nullable String value) {
            this.baseSource = value;
            return this;
        }

        /**
         * Sets baseCommit.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder baseCommit(final @Nullable String value) {
            this.baseCommit = value;
            return this;
        }

        /**
         * Sets baseBehind.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder baseBehind(final @Nullable Long value) {
            this.baseBehind = value;
            return this;
        }

        /**
         * Sets baseBehindWhy.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder baseBehindWhy(final @Nullable String value) {
            this.baseBehindWhy = value;
            return this;
        }

        /**
         * Sets exitCode.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder exitCode(final @Nullable Long value) {
            this.exitCode = value;
            return this;
        }

        /**
         * Sets reason.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder reason(final @Nullable String value) {
            this.reason = value;
            return this;
        }

        /**
         * Sets givenRefused.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder givenRefused(final @Nullable String value) {
            this.givenRefused = value;
            return this;
        }

        /**
         * Sets nameNote.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder nameNote(final @Nullable String value) {
            this.nameNote = value;
            return this;
        }

        /**
         * Sets output.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder output(final @Nullable List<String> value) {
            this.output = value;
            return this;
        }

        /**
         * Sets action.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder action(final @Nullable String value) {
            this.action = value;
            return this;
        }

        /**
         * Sets helpersStarted.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder helpersStarted(final @Nullable Long value) {
            this.helpersStarted = value;
            return this;
        }

        /**
         * Sets helpersRecorded.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder helpersRecorded(final @Nullable Long value) {
            this.helpersRecorded = value;
            return this;
        }

        /**
         * Sets problems.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder problems(final @Nullable List<String> value) {
            this.problems = value;
            return this;
        }

        /**
         * Sets imageDrift.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder imageDrift(final @Nullable String value) {
            this.imageDrift = value;
            return this;
        }

        /**
         * Sets runLine.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder runLine(final @Nullable String value) {
            this.runLine = value;
            return this;
        }

        /**
         * Sets result.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder result(final @Nullable String value) {
            this.result = value;
            return this;
        }

        /**
         * Sets resultKind.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder resultKind(final @Nullable String value) {
            this.resultKind = value;
            return this;
        }

        /**
         * Sets resultCut.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder resultCut(final @Nullable Boolean value) {
            this.resultCut = value;
            return this;
        }

        /**
         * Sets checkoutMade.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder checkoutMade(final @Nullable MadeCheckout value) {
            this.checkoutMade = value;
            return this;
        }

        /**
         * Sets sources.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder sources(final @Nullable List<Subtree> value) {
            this.sources = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public StartAnswer build() {
            return new StartAnswer(
                    this.line,
                    this.step,
                    this.certify,
                    this.steps,
                    this.container,
                    this.baseBranch,
                    this.baseSource,
                    this.baseCommit,
                    this.baseBehind,
                    this.baseBehindWhy,
                    this.exitCode,
                    this.reason,
                    this.givenRefused,
                    this.nameNote,
                    this.output,
                    this.action,
                    this.helpersStarted,
                    this.helpersRecorded,
                    this.problems,
                    this.imageDrift,
                    this.runLine,
                    this.result,
                    this.resultKind,
                    this.resultCut,
                    this.checkoutMade,
                    this.sources);
        }
    }
}
