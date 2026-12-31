package org.fuin.porelo.contracts.daemon;

import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.fuin.porelo.contracts.base.Json;
import org.fuin.porelo.contracts.daemon.taskcontrol.Task;

/**
 * A task's row as a daemon answers it that says nothing beyond what every row says, and what a test
 * adds.
 */
final class SilentTask {

    private static final String TEXTS =
            "name project repository commit securityClass state agent provider model modelLabel"
                    + " modelFrom mode prompt branch forgeBranch certifiedUntil since activity"
                    + " lastWrote workspace waitingFor clearance label callerKey task short named"
                    + " display startAction startDetail phase screen screenWaitingFor lastMessage asked"
                    + " askedFrom session run buildReader buildProblem";
    private static final String FLAGS =
            "running noAgent certified screenUnproven sessionContinued projectServices";
    private static final String NUMBERS =
            "helpers minutes inboxWaiting reports waiting handInLimit takeOutLimit";
    private static final String LISTS = "landed files builds rights toolGrants readLanded sources";
    private static final String MAPS = "credentials grants parameters";

    private static Stream<String> members(final String names, final String value) {
        return Stream.of(names.split(" ")).map(name -> "\"" + name + "\":" + value);
    }

    private SilentTask() {}

    /** A row whose certificate is not meant to end, unless {@code more} says it. */
    static Task task(final String more) {
        final String member = "certificateMeantToEnd";
        return Task.read(
                        Json.parseExact(
                                document(
                                        more.contains(member)
                                                ? more
                                                : more + ",\"" + member + "\":false")))
                .orThrow();
    }

    /** The row's text without whether its certificate is meant to end, which {@code more} adds. */
    static String document(final String more) {
        final String members =
                Stream.of(
                                members(TEXTS, "\"\""),
                                members(FLAGS, "false"),
                                members(NUMBERS, "0"),
                                members(LISTS, "[]"),
                                members(MAPS, "{}"))
                        .flatMap(each -> each)
                        .collect(Collectors.joining(","));
        return "{" + members + more + "}";
    }
}
