package org.fuin.porelo.contracts.planner;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The record PlanProblemParameters.
 *
 * @param project The member project.
 * @param story The member story.
 * @param issue The member issue.
 * @param repository The member repository.
 * @param branch The branch of the source a SaveFromElsewhere refusal names, when it named one.
 * @param save The held save a resend or a drop is refused for.
 * @param address A forge's https origin, for NoForgeAccess.
 * @param right The right a forge names as missing, for NoForgeAccess, when it names one; for
 *     NeedsRight the right of the planner's own the task's role lacks.
 * @param directory The directory an ItemsDirectoryRefused refusal names, absolute: the person's own
 *     choice, named to them over the person's socket, unlike a path in a refusal's reason.
 * @param item The member item.
 * @param line The number of the line a TextDated refusal names in the text sent, counted from 1.
 * @param text The line a TextDated refusal names, as sent.
 * @param warnings Each line a TextNeedsConfirm refusal names as naming who asked for it, as
 *     `&lt;part&gt; line &lt;n&gt;: &lt;line&gt;`.
 * @param changed The targets an ItemChanged refusal names, each once.
 * @param items Each target an ItemChanged refusal names, as the store holds it now or gone.
 * @param missing The targets a BasisIncomplete refusal names, for which `seen` holds no version.
 * @param field The member of a new issue's or an edit's body a refusal is about, or empty.
 * @param from A move's state it left, or for BoardLoading the place the board is read from, such as
 *     GitHub.
 * @param to The member to.
 * @param read The entries a BoardLoading read has read so far.
 * @param total The entries the last read held, for BoardLoading, when one was read before.
 * @param since When a BoardLoading read began.
 * @param retryAfter The seconds a VaultLocked refusal asks the caller to wait before asking again,
 *     the same as its Retry-After header, so a caller reading either is told the same.
 * @param nothingSaved For SavesUnavailable, whether nothing of the call was written to the tracker
 *     nor will be, so it may be sent again with the same `requestKey`; false when it may stand or
 *     still be written.
 * @param until For Busy, the time in UTC after which the planner sends itself a save the tracker
 *     turned away for its rate limit; present only for such a save.
 * @param reason The member reason.
 * @param issues Comma-joined, each issue with its state.
 * @param pushed Comma-joined repositories.
 * @param failed The member failed.
 * @param detail The member detail.
 * @param faults An idea's or a stage result's faults, each starting with the field it names, in
 *     fixed words.
 * @param part The text part a refused text write is about, by its heading as the text writes it
 *     (What must be true, Plan), or `title`; empty when the write names no one part. For TextDated
 *     also a section's own heading, `paragraph` for a loose paragraph, `words` for the first words
 *     to an assistant, or `answer` for the person's words to an analysis's question. For an
 *     InvalidName refusal of a page's continuation that belongs to another selection, `next`,
 *     beside the project.
 * @param fault What is wrong in the part a refused text write names.
 * @param found The line of the part that holds the fault, at most its first 200 characters, each
 *     control or text-turning character in it shown as U+FFFD; empty for LENGTH and SECTIONS. For a
 *     QuerySyntax refusal, the offending token.
 * @param key The key of a new issue of a board change a KeyRefused or NoSuchKey refusal names.
 * @param position Where in the text a QuerySyntax or WrongType refusal stands, counted from 1 in
 *     characters.
 * @param expected What a QuerySyntax refusal expected, or the type a WrongType refusal names, as
 *     words.
 * @param view The view an UnknownView, UnknownColumn, WrongType or ViewUnavailable refusal names,
 *     at most 200 characters.
 * @param views The member views.
 * @param column The column an UnknownColumn or WrongType refusal names, at most 200 characters.
 * @param columns The member columns.
 * @param characters How many characters a QueryTooLong text has.
 * @param most How many characters a text may have; for VariantLimit how many variants a plan may
 *     keep, for VariantTooLarge how many bytes one may have; for DeputyLimit how often an answer
 *     may be given for an issue; for BoundReached the most sub-agents of the lane, or the highest
 *     WIP limit where no lane and no story is named.
 * @param oldest The oldest revision of the plan's events kept, for RevisionGone.
 * @param tasks The member tasks.
 * @param task The member task.
 * @param offer The member offer.
 * @param event The member event.
 * @param rounds The member rounds.
 * @param checks For DraftNotReady, each open check of the draft, as getDraft names it; for
 *     DraftAnalysisNotAccepted, the one check ANALYSIS_NOT_ACCEPTED or ANALYSIS_NOT_MADE.
 * @param analysis For DraftAnalysisNotAccepted, the draft's analysis, absent while none is made.
 * @param functions For FunctionsNotOffered, each function the work needs and this machine's Porelo
 *     does not offer, once, by the name Porelo's contract gives it, such as Gate; at least one. A
 *     reader shows a name it does not know.
 * @param plan The plan a refusal of a plan's deputy, of its assistant or of a plan's work names.
 * @param bound The bound the person set for the story a BoundReached refusal names; absent where
 *     they set none, and then nothing may be added.
 * @param used What the assistant already added to the story a BoundReached refusal names; absent
 *     where `bound` is.
 * @param lane The lane a BoundReached or InvalidInput refusal is about.
 * @param answer The answer a NotTheDeputys or DeputyLimit refusal names.
 * @param finding The finding a ReportNotConfirmed refusal names.
 * @param state For PlanNotRunning, HELD or ENDED; for ItemMoved, where the item or the task stands
 *     now.
 * @param maker For ItemMoved, who made the change, one of the kinds of PlanMaker.
 * @param revision For ItemMoved, the plan's revision that holds the change.
 * @param operation The operation an OperationNotGranted refusal names, as this description names
 *     it.
 * @param role For ToolNotReleased, the role of the work rules that names the tool.
 * @param server For ToolNotReleased, the service or outside MCP server the role names; absent where
 *     Porelo could not judge the role's tools.
 * @param entry For ToolNotReleased, the entry of the role the project's file does not release, as
 *     Porelo's Start names it; absent where the file does not list the server, and with `server`.
 * @param projectFileLines For ProjectFileLacks, the lines `project.yml` still lacks, as
 *     AssistantStart gives them.
 */
public record PlanProblemParameters(
        @Nullable String project,
        @Nullable String story,
        @Nullable String issue,
        @Nullable String repository,
        @Nullable String branch,
        @Nullable String save,
        @Nullable String address,
        @Nullable String right,
        @Nullable String directory,
        @Nullable String item,
        @Nullable Long line,
        @Nullable String text,
        @Nullable List<String> warnings,
        @Nullable List<String> changed,
        @Nullable List<ChangedItem> items,
        @Nullable List<String> missing,
        @Nullable String field,
        @Nullable String from,
        @Nullable String to,
        @Nullable Long read,
        @Nullable Long total,
        @Nullable String since,
        @Nullable Long retryAfter,
        @Nullable Boolean nothingSaved,
        @Nullable String until,
        @Nullable String reason,
        @Nullable String issues,
        @Nullable String pushed,
        @Nullable String failed,
        @Nullable String detail,
        @Nullable List<String> faults,
        @Nullable String part,
        @Nullable String fault,
        @Nullable String found,
        @Nullable String key,
        @Nullable Long position,
        @Nullable List<String> expected,
        @Nullable String view,
        @Nullable List<String> views,
        @Nullable String column,
        @Nullable List<String> columns,
        @Nullable Long characters,
        @Nullable Long most,
        @Nullable Long oldest,
        @Nullable List<String> tasks,
        @Nullable String task,
        @Nullable String offer,
        @Nullable String event,
        @Nullable Long rounds,
        @Nullable List<PlanDraftCheck> checks,
        @Nullable String analysis,
        @Nullable List<String> functions,
        @Nullable String plan,
        @Nullable PlanStoryBound bound,
        @Nullable PlanStoryUsed used,
        @Nullable String lane,
        @Nullable String answer,
        @Nullable String finding,
        @Nullable String state,
        @Nullable String maker,
        @Nullable Long revision,
        @Nullable String operation,
        @Nullable String role,
        @Nullable String server,
        @Nullable String entry,
        @Nullable List<String> projectFileLines)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<PlanProblemParameters> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String project = members_.optional("project", Shapes.TEXT);
                        final String story = members_.optional("story", Shapes.TEXT);
                        final String issue = members_.optional("issue", Shapes.TEXT);
                        final String repository = members_.optional("repository", Shapes.TEXT);
                        final String branch = members_.optional("branch", Shapes.TEXT);
                        final String save = members_.optional("save", Shapes.TEXT);
                        final String address = members_.optional("address", Shapes.TEXT);
                        final String right = members_.optional("right", Shapes.TEXT);
                        final String directory = members_.optional("directory", Shapes.TEXT);
                        final String item = members_.optional("item", Shapes.TEXT);
                        final Long line = members_.optional("line", Shapes.WHOLE);
                        final String text = members_.optional("text", Shapes.TEXT);
                        final List<String> warnings =
                                members_.optional("warnings", Shapes.list(Shapes.TEXT));
                        final List<String> changed =
                                members_.optional("changed", Shapes.list(Shapes.TEXT));
                        final List<ChangedItem> items =
                                members_.optional("items", Shapes.list(ChangedItem.SHAPE));
                        final List<String> missing =
                                members_.optional("missing", Shapes.list(Shapes.TEXT));
                        final String field = members_.optional("field", Shapes.TEXT);
                        final String from = members_.optional("from", Shapes.TEXT);
                        final String to = members_.optional("to", Shapes.TEXT);
                        final Long read = members_.optional("read", Shapes.WHOLE);
                        final Long total = members_.optional("total", Shapes.WHOLE);
                        final String since = members_.optional("since", Shapes.TEXT);
                        final Long retryAfter = members_.optional("retryAfter", Shapes.WHOLE);
                        final Boolean nothingSaved =
                                members_.optional("nothingSaved", Shapes.TRUTH);
                        final String until = members_.optional("until", Shapes.TEXT);
                        final String reason = members_.optional("reason", Shapes.TEXT);
                        final String issues = members_.optional("issues", Shapes.TEXT);
                        final String pushed = members_.optional("pushed", Shapes.TEXT);
                        final String failed = members_.optional("failed", Shapes.TEXT);
                        final String detail = members_.optional("detail", Shapes.TEXT);
                        final List<String> faults =
                                members_.optional("faults", Shapes.list(Shapes.TEXT));
                        final String part = members_.optional("part", Shapes.TEXT);
                        final String fault = members_.optional("fault", Shapes.TEXT);
                        final String found = members_.optional("found", Shapes.TEXT);
                        final String key = members_.optional("key", Shapes.TEXT);
                        final Long position = members_.optional("position", Shapes.WHOLE);
                        final List<String> expected =
                                members_.optional("expected", Shapes.list(Shapes.TEXT));
                        final String view = members_.optional("view", Shapes.TEXT);
                        final List<String> views =
                                members_.optional("views", Shapes.list(Shapes.TEXT));
                        final String column = members_.optional("column", Shapes.TEXT);
                        final List<String> columns =
                                members_.optional("columns", Shapes.list(Shapes.TEXT));
                        final Long characters = members_.optional("characters", Shapes.WHOLE);
                        final Long most = members_.optional("most", Shapes.WHOLE);
                        final Long oldest = members_.optional("oldest", Shapes.WHOLE);
                        final List<String> tasks =
                                members_.optional("tasks", Shapes.list(Shapes.TEXT));
                        final String task = members_.optional("task", Shapes.TEXT);
                        final String offer = members_.optional("offer", Shapes.TEXT);
                        final String event = members_.optional("event", Shapes.TEXT);
                        final Long rounds = members_.optional("rounds", Shapes.WHOLE);
                        final List<PlanDraftCheck> checks =
                                members_.optional("checks", Shapes.list(PlanDraftCheck.SHAPE));
                        final String analysis = members_.optional("analysis", Shapes.TEXT);
                        final List<String> functions =
                                members_.optional("functions", Shapes.list(Shapes.TEXT));
                        final String plan = members_.optional("plan", Shapes.TEXT);
                        final PlanStoryBound bound =
                                members_.optional("bound", PlanStoryBound.SHAPE);
                        final PlanStoryUsed used = members_.optional("used", PlanStoryUsed.SHAPE);
                        final String lane = members_.optional("lane", Shapes.TEXT);
                        final String answer = members_.optional("answer", Shapes.TEXT);
                        final String finding = members_.optional("finding", Shapes.TEXT);
                        final String state = members_.optional("state", Shapes.TEXT);
                        final String maker = members_.optional("maker", Shapes.TEXT);
                        final Long revision = members_.optional("revision", Shapes.WHOLE);
                        final String operation = members_.optional("operation", Shapes.TEXT);
                        final String role = members_.optional("role", Shapes.TEXT);
                        final String server = members_.optional("server", Shapes.TEXT);
                        final String entry = members_.optional("entry", Shapes.TEXT);
                        final List<String> projectFileLines =
                                members_.optional("projectFileLines", Shapes.list(Shapes.TEXT));
                        if (!members_.sound()) {
                            return null;
                        }
                        return new PlanProblemParameters(
                                project,
                                story,
                                issue,
                                repository,
                                branch,
                                save,
                                address,
                                right,
                                directory,
                                item,
                                line,
                                text,
                                warnings,
                                changed,
                                items,
                                missing,
                                field,
                                from,
                                to,
                                read,
                                total,
                                since,
                                retryAfter,
                                nothingSaved,
                                until,
                                reason,
                                issues,
                                pushed,
                                failed,
                                detail,
                                faults,
                                part,
                                fault,
                                found,
                                key,
                                position,
                                expected,
                                view,
                                views,
                                column,
                                columns,
                                characters,
                                most,
                                oldest,
                                tasks,
                                task,
                                offer,
                                event,
                                rounds,
                                checks,
                                analysis,
                                functions,
                                plan,
                                bound,
                                used,
                                lane,
                                answer,
                                finding,
                                state,
                                maker,
                                revision,
                                operation,
                                role,
                                server,
                                entry,
                                projectFileLines);
                    });

    /** Refuses a missing member and copies the lists. */
    public PlanProblemParameters {
        warnings = warnings == null ? null : List.copyOf(warnings);
        changed = changed == null ? null : List.copyOf(changed);
        items = items == null ? null : List.copyOf(items);
        missing = missing == null ? null : List.copyOf(missing);
        faults = faults == null ? null : List.copyOf(faults);
        expected = expected == null ? null : List.copyOf(expected);
        views = views == null ? null : List.copyOf(views);
        columns = columns == null ? null : List.copyOf(columns);
        tasks = tasks == null ? null : List.copyOf(tasks);
        checks = checks == null ? null : List.copyOf(checks);
        functions = functions == null ? null : List.copyOf(functions);
        projectFileLines = projectFileLines == null ? null : List.copyOf(projectFileLines);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PlanProblemParameters> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        if (this.project != null) {
            document.put("project", this.project);
        }
        if (this.story != null) {
            document.put("story", this.story);
        }
        if (this.issue != null) {
            document.put("issue", this.issue);
        }
        if (this.repository != null) {
            document.put("repository", this.repository);
        }
        if (this.branch != null) {
            document.put("branch", this.branch);
        }
        if (this.save != null) {
            document.put("save", this.save);
        }
        if (this.address != null) {
            document.put("address", this.address);
        }
        if (this.right != null) {
            document.put("right", this.right);
        }
        if (this.directory != null) {
            document.put("directory", this.directory);
        }
        if (this.item != null) {
            document.put("item", this.item);
        }
        if (this.line != null) {
            document.put("line", this.line);
        }
        if (this.text != null) {
            document.put("text", this.text);
        }
        if (this.warnings != null) {
            document.put("warnings", this.warnings);
        }
        if (this.changed != null) {
            document.put("changed", this.changed);
        }
        if (this.items != null) {
            document.put("items", Shapes.each(this.items, each1 -> each1.toDocument()));
        }
        if (this.missing != null) {
            document.put("missing", this.missing);
        }
        if (this.field != null) {
            document.put("field", this.field);
        }
        if (this.from != null) {
            document.put("from", this.from);
        }
        if (this.to != null) {
            document.put("to", this.to);
        }
        if (this.read != null) {
            document.put("read", this.read);
        }
        if (this.total != null) {
            document.put("total", this.total);
        }
        if (this.since != null) {
            document.put("since", this.since);
        }
        if (this.retryAfter != null) {
            document.put("retryAfter", this.retryAfter);
        }
        if (this.nothingSaved != null) {
            document.put("nothingSaved", this.nothingSaved);
        }
        if (this.until != null) {
            document.put("until", this.until);
        }
        if (this.reason != null) {
            document.put("reason", this.reason);
        }
        if (this.issues != null) {
            document.put("issues", this.issues);
        }
        if (this.pushed != null) {
            document.put("pushed", this.pushed);
        }
        if (this.failed != null) {
            document.put("failed", this.failed);
        }
        if (this.detail != null) {
            document.put("detail", this.detail);
        }
        if (this.faults != null) {
            document.put("faults", this.faults);
        }
        if (this.part != null) {
            document.put("part", this.part);
        }
        if (this.fault != null) {
            document.put("fault", this.fault);
        }
        if (this.found != null) {
            document.put("found", this.found);
        }
        if (this.key != null) {
            document.put("key", this.key);
        }
        if (this.position != null) {
            document.put("position", this.position);
        }
        if (this.expected != null) {
            document.put("expected", this.expected);
        }
        if (this.view != null) {
            document.put("view", this.view);
        }
        if (this.views != null) {
            document.put("views", this.views);
        }
        if (this.column != null) {
            document.put("column", this.column);
        }
        if (this.columns != null) {
            document.put("columns", this.columns);
        }
        if (this.characters != null) {
            document.put("characters", this.characters);
        }
        if (this.most != null) {
            document.put("most", this.most);
        }
        if (this.oldest != null) {
            document.put("oldest", this.oldest);
        }
        if (this.tasks != null) {
            document.put("tasks", this.tasks);
        }
        if (this.task != null) {
            document.put("task", this.task);
        }
        if (this.offer != null) {
            document.put("offer", this.offer);
        }
        if (this.event != null) {
            document.put("event", this.event);
        }
        if (this.rounds != null) {
            document.put("rounds", this.rounds);
        }
        if (this.checks != null) {
            document.put("checks", Shapes.each(this.checks, each1 -> each1.toDocument()));
        }
        if (this.analysis != null) {
            document.put("analysis", this.analysis);
        }
        if (this.functions != null) {
            document.put("functions", this.functions);
        }
        if (this.plan != null) {
            document.put("plan", this.plan);
        }
        if (this.bound != null) {
            document.put("bound", this.bound.toDocument());
        }
        if (this.used != null) {
            document.put("used", this.used.toDocument());
        }
        if (this.lane != null) {
            document.put("lane", this.lane);
        }
        if (this.answer != null) {
            document.put("answer", this.answer);
        }
        if (this.finding != null) {
            document.put("finding", this.finding);
        }
        if (this.state != null) {
            document.put("state", this.state);
        }
        if (this.maker != null) {
            document.put("maker", this.maker);
        }
        if (this.revision != null) {
            document.put("revision", this.revision);
        }
        if (this.operation != null) {
            document.put("operation", this.operation);
        }
        if (this.role != null) {
            document.put("role", this.role);
        }
        if (this.server != null) {
            document.put("server", this.server);
        }
        if (this.entry != null) {
            document.put("entry", this.entry);
        }
        if (this.projectFileLines != null) {
            document.put("projectFileLines", this.projectFileLines);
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
                .story(this.story)
                .issue(this.issue)
                .repository(this.repository)
                .branch(this.branch)
                .save(this.save)
                .address(this.address)
                .right(this.right)
                .directory(this.directory)
                .item(this.item)
                .line(this.line)
                .text(this.text)
                .warnings(this.warnings)
                .changed(this.changed)
                .items(this.items)
                .missing(this.missing)
                .field(this.field)
                .from(this.from)
                .to(this.to)
                .read(this.read)
                .total(this.total)
                .since(this.since)
                .retryAfter(this.retryAfter)
                .nothingSaved(this.nothingSaved)
                .until(this.until)
                .reason(this.reason)
                .issues(this.issues)
                .pushed(this.pushed)
                .failed(this.failed)
                .detail(this.detail)
                .faults(this.faults)
                .part(this.part)
                .fault(this.fault)
                .found(this.found)
                .key(this.key)
                .position(this.position)
                .expected(this.expected)
                .view(this.view)
                .views(this.views)
                .column(this.column)
                .columns(this.columns)
                .characters(this.characters)
                .most(this.most)
                .oldest(this.oldest)
                .tasks(this.tasks)
                .task(this.task)
                .offer(this.offer)
                .event(this.event)
                .rounds(this.rounds)
                .checks(this.checks)
                .analysis(this.analysis)
                .functions(this.functions)
                .plan(this.plan)
                .bound(this.bound)
                .used(this.used)
                .lane(this.lane)
                .answer(this.answer)
                .finding(this.finding)
                .state(this.state)
                .maker(this.maker)
                .revision(this.revision)
                .operation(this.operation)
                .role(this.role)
                .server(this.server)
                .entry(this.entry)
                .projectFileLines(this.projectFileLines);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PlanProblemParameters[project, story, issue, repository, branch, save, address,"
                   + " right, directory, item, line, text, warnings, changed, items, missing,"
                   + " field, from, to, read, total, since, retryAfter, nothingSaved, until,"
                   + " reason, issues, pushed, failed, detail, faults, part, fault, found, key,"
                   + " position, expected, view, views, column, columns, characters, most, oldest,"
                   + " tasks, task, offer, event, rounds, checks, analysis, functions, plan, bound,"
                   + " used, lane, answer, finding, state, maker, revision, operation, role,"
                   + " server, entry, projectFileLines]";
    }

    /** The words {@code fault} has today; a reader passes over one it does not know. */
    public static final class FaultWords {
        /** HEADING. */
        public static final String HEADING = "HEADING";

        /** LEAD. */
        public static final String LEAD = "LEAD";

        /** BLANK_LINE. */
        public static final String BLANK_LINE = "BLANK_LINE";

        /** CODE_BLOCK. */
        public static final String CODE_BLOCK = "CODE_BLOCK";

        /** HTML_COMMENT. */
        public static final String HTML_COMMENT = "HTML_COMMENT";

        /** OPEN_BLOCK. */
        public static final String OPEN_BLOCK = "OPEN_BLOCK";

        /** LENGTH. */
        public static final String LENGTH = "LENGTH";

        /** SECTIONS. */
        public static final String SECTIONS = "SECTIONS";

        private FaultWords() {
            throw new UnsupportedOperationException("Utility class");
        }
    }

    /** The words {@code event} has today; a reader passes over one it does not know. */
    public static final class EventWords {
        /** STARTED. */
        public static final String STARTED = "STARTED";

        /** ENDED. */
        public static final String ENDED = "ENDED";

        /** STOPPED. */
        public static final String STOPPED = "STOPPED";

        /** LANDED. */
        public static final String LANDED = "LANDED";

        private EventWords() {
            throw new UnsupportedOperationException("Utility class");
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String project;
        private @Nullable String story;
        private @Nullable String issue;
        private @Nullable String repository;
        private @Nullable String branch;
        private @Nullable String save;
        private @Nullable String address;
        private @Nullable String right;
        private @Nullable String directory;
        private @Nullable String item;
        private @Nullable Long line;
        private @Nullable String text;
        private @Nullable List<String> warnings;
        private @Nullable List<String> changed;
        private @Nullable List<ChangedItem> items;
        private @Nullable List<String> missing;
        private @Nullable String field;
        private @Nullable String from;
        private @Nullable String to;
        private @Nullable Long read;
        private @Nullable Long total;
        private @Nullable String since;
        private @Nullable Long retryAfter;
        private @Nullable Boolean nothingSaved;
        private @Nullable String until;
        private @Nullable String reason;
        private @Nullable String issues;
        private @Nullable String pushed;
        private @Nullable String failed;
        private @Nullable String detail;
        private @Nullable List<String> faults;
        private @Nullable String part;
        private @Nullable String fault;
        private @Nullable String found;
        private @Nullable String key;
        private @Nullable Long position;
        private @Nullable List<String> expected;
        private @Nullable String view;
        private @Nullable List<String> views;
        private @Nullable String column;
        private @Nullable List<String> columns;
        private @Nullable Long characters;
        private @Nullable Long most;
        private @Nullable Long oldest;
        private @Nullable List<String> tasks;
        private @Nullable String task;
        private @Nullable String offer;
        private @Nullable String event;
        private @Nullable Long rounds;
        private @Nullable List<PlanDraftCheck> checks;
        private @Nullable String analysis;
        private @Nullable List<String> functions;
        private @Nullable String plan;
        private @Nullable PlanStoryBound bound;
        private @Nullable PlanStoryUsed used;
        private @Nullable String lane;
        private @Nullable String answer;
        private @Nullable String finding;
        private @Nullable String state;
        private @Nullable String maker;
        private @Nullable Long revision;
        private @Nullable String operation;
        private @Nullable String role;
        private @Nullable String server;
        private @Nullable String entry;
        private @Nullable List<String> projectFileLines;

        private Builder() {}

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
         * Sets story.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder story(final @Nullable String value) {
            this.story = value;
            return this;
        }

        /**
         * Sets issue.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder issue(final @Nullable String value) {
            this.issue = value;
            return this;
        }

        /**
         * Sets repository.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder repository(final @Nullable String value) {
            this.repository = value;
            return this;
        }

        /**
         * Sets branch.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder branch(final @Nullable String value) {
            this.branch = value;
            return this;
        }

        /**
         * Sets save.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder save(final @Nullable String value) {
            this.save = value;
            return this;
        }

        /**
         * Sets address.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder address(final @Nullable String value) {
            this.address = value;
            return this;
        }

        /**
         * Sets right.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder right(final @Nullable String value) {
            this.right = value;
            return this;
        }

        /**
         * Sets directory.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder directory(final @Nullable String value) {
            this.directory = value;
            return this;
        }

        /**
         * Sets item.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder item(final @Nullable String value) {
            this.item = value;
            return this;
        }

        /**
         * Sets line.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder line(final @Nullable Long value) {
            this.line = value;
            return this;
        }

        /**
         * Sets text.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder text(final @Nullable String value) {
            this.text = value;
            return this;
        }

        /**
         * Sets warnings.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder warnings(final @Nullable List<String> value) {
            this.warnings = value;
            return this;
        }

        /**
         * Sets changed.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder changed(final @Nullable List<String> value) {
            this.changed = value;
            return this;
        }

        /**
         * Sets items.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder items(final @Nullable List<ChangedItem> value) {
            this.items = value;
            return this;
        }

        /**
         * Sets missing.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder missing(final @Nullable List<String> value) {
            this.missing = value;
            return this;
        }

        /**
         * Sets field.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder field(final @Nullable String value) {
            this.field = value;
            return this;
        }

        /**
         * Sets from.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder from(final @Nullable String value) {
            this.from = value;
            return this;
        }

        /**
         * Sets to.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder to(final @Nullable String value) {
            this.to = value;
            return this;
        }

        /**
         * Sets read.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder read(final @Nullable Long value) {
            this.read = value;
            return this;
        }

        /**
         * Sets total.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder total(final @Nullable Long value) {
            this.total = value;
            return this;
        }

        /**
         * Sets since.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder since(final @Nullable String value) {
            this.since = value;
            return this;
        }

        /**
         * Sets retryAfter.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder retryAfter(final @Nullable Long value) {
            this.retryAfter = value;
            return this;
        }

        /**
         * Sets nothingSaved.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder nothingSaved(final @Nullable Boolean value) {
            this.nothingSaved = value;
            return this;
        }

        /**
         * Sets until.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder until(final @Nullable String value) {
            this.until = value;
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
         * Sets issues.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder issues(final @Nullable String value) {
            this.issues = value;
            return this;
        }

        /**
         * Sets pushed.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder pushed(final @Nullable String value) {
            this.pushed = value;
            return this;
        }

        /**
         * Sets failed.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder failed(final @Nullable String value) {
            this.failed = value;
            return this;
        }

        /**
         * Sets detail.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder detail(final @Nullable String value) {
            this.detail = value;
            return this;
        }

        /**
         * Sets faults.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder faults(final @Nullable List<String> value) {
            this.faults = value;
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
         * Sets fault.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder fault(final @Nullable String value) {
            this.fault = value;
            return this;
        }

        /**
         * Sets found.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder found(final @Nullable String value) {
            this.found = value;
            return this;
        }

        /**
         * Sets key.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder key(final @Nullable String value) {
            this.key = value;
            return this;
        }

        /**
         * Sets position.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder position(final @Nullable Long value) {
            this.position = value;
            return this;
        }

        /**
         * Sets expected.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder expected(final @Nullable List<String> value) {
            this.expected = value;
            return this;
        }

        /**
         * Sets view.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder view(final @Nullable String value) {
            this.view = value;
            return this;
        }

        /**
         * Sets views.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder views(final @Nullable List<String> value) {
            this.views = value;
            return this;
        }

        /**
         * Sets column.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder column(final @Nullable String value) {
            this.column = value;
            return this;
        }

        /**
         * Sets columns.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder columns(final @Nullable List<String> value) {
            this.columns = value;
            return this;
        }

        /**
         * Sets characters.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder characters(final @Nullable Long value) {
            this.characters = value;
            return this;
        }

        /**
         * Sets most.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder most(final @Nullable Long value) {
            this.most = value;
            return this;
        }

        /**
         * Sets oldest.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder oldest(final @Nullable Long value) {
            this.oldest = value;
            return this;
        }

        /**
         * Sets tasks.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder tasks(final @Nullable List<String> value) {
            this.tasks = value;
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
         * Sets offer.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder offer(final @Nullable String value) {
            this.offer = value;
            return this;
        }

        /**
         * Sets event.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder event(final @Nullable String value) {
            this.event = value;
            return this;
        }

        /**
         * Sets rounds.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder rounds(final @Nullable Long value) {
            this.rounds = value;
            return this;
        }

        /**
         * Sets checks.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder checks(final @Nullable List<PlanDraftCheck> value) {
            this.checks = value;
            return this;
        }

        /**
         * Sets analysis.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder analysis(final @Nullable String value) {
            this.analysis = value;
            return this;
        }

        /**
         * Sets functions.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder functions(final @Nullable List<String> value) {
            this.functions = value;
            return this;
        }

        /**
         * Sets plan.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder plan(final @Nullable String value) {
            this.plan = value;
            return this;
        }

        /**
         * Sets bound.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder bound(final @Nullable PlanStoryBound value) {
            this.bound = value;
            return this;
        }

        /**
         * Sets used.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder used(final @Nullable PlanStoryUsed value) {
            this.used = value;
            return this;
        }

        /**
         * Sets lane.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder lane(final @Nullable String value) {
            this.lane = value;
            return this;
        }

        /**
         * Sets answer.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder answer(final @Nullable String value) {
            this.answer = value;
            return this;
        }

        /**
         * Sets finding.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder finding(final @Nullable String value) {
            this.finding = value;
            return this;
        }

        /**
         * Sets state.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder state(final @Nullable String value) {
            this.state = value;
            return this;
        }

        /**
         * Sets maker.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder maker(final @Nullable String value) {
            this.maker = value;
            return this;
        }

        /**
         * Sets revision.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder revision(final @Nullable Long value) {
            this.revision = value;
            return this;
        }

        /**
         * Sets operation.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder operation(final @Nullable String value) {
            this.operation = value;
            return this;
        }

        /**
         * Sets role.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder role(final @Nullable String value) {
            this.role = value;
            return this;
        }

        /**
         * Sets server.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder server(final @Nullable String value) {
            this.server = value;
            return this;
        }

        /**
         * Sets entry.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder entry(final @Nullable String value) {
            this.entry = value;
            return this;
        }

        /**
         * Sets projectFileLines.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder projectFileLines(final @Nullable List<String> value) {
            this.projectFileLines = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PlanProblemParameters build() {
            return new PlanProblemParameters(
                    this.project,
                    this.story,
                    this.issue,
                    this.repository,
                    this.branch,
                    this.save,
                    this.address,
                    this.right,
                    this.directory,
                    this.item,
                    this.line,
                    this.text,
                    this.warnings,
                    this.changed,
                    this.items,
                    this.missing,
                    this.field,
                    this.from,
                    this.to,
                    this.read,
                    this.total,
                    this.since,
                    this.retryAfter,
                    this.nothingSaved,
                    this.until,
                    this.reason,
                    this.issues,
                    this.pushed,
                    this.failed,
                    this.detail,
                    this.faults,
                    this.part,
                    this.fault,
                    this.found,
                    this.key,
                    this.position,
                    this.expected,
                    this.view,
                    this.views,
                    this.column,
                    this.columns,
                    this.characters,
                    this.most,
                    this.oldest,
                    this.tasks,
                    this.task,
                    this.offer,
                    this.event,
                    this.rounds,
                    this.checks,
                    this.analysis,
                    this.functions,
                    this.plan,
                    this.bound,
                    this.used,
                    this.lane,
                    this.answer,
                    this.finding,
                    this.state,
                    this.maker,
                    this.revision,
                    this.operation,
                    this.role,
                    this.server,
                    this.entry,
                    this.projectFileLines);
        }
    }
}
