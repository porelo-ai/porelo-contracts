package org.fuin.porelo.contracts.daemon;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.fuin.porelo.contracts.base.Json;
import org.fuin.porelo.contracts.daemon.taskcontrol.HelperEnded;
import org.fuin.porelo.contracts.daemon.taskcontrol.Task;
import org.junit.jupiter.api.Test;

/** A task whose helpers ended for want of memory, and one of which nothing is known. */
class HelpersEndedTest {

    private static final String TEXTS =
            "name project repository commit securityClass state agent provider model modelLabel modelFrom mode prompt"
                    + " branch forgeBranch certifiedUntil since activity lastWrote workspace waitingFor clearance label"
                    + " callerKey task short named display startAction startDetail phase screen screenWaitingFor"
                    + " lastMessage asked askedFrom session run buildReader buildProblem";
    private static final String FLAGS =
            "running noAgent certified screenUnproven sessionContinued projectServices";
    private static final String NUMBERS =
            "helpers minutes inboxWaiting reports waiting handInLimit";
    private static final String LISTS = "landed files builds rights toolGrants readLanded sources";
    private static final String MAPS = "credentials grants parameters";

    private static Stream<String> members(final String names, final String value) {
        return Stream.of(names.split(" ")).map(name -> "\"" + name + "\":" + value);
    }

    private static Task task(final String more) {
        final String members =
                Stream.of(
                                members(TEXTS, "\"\""),
                                members(FLAGS, "false"),
                                members(NUMBERS, "0"),
                                members(LISTS, "[]"),
                                members(MAPS, "{}"))
                        .flatMap(each -> each)
                        .collect(Collectors.joining(","));
        return Task.read(Json.parseExact("{" + members + more + "}")).orThrow();
    }

    @Test
    void aHelperOfAWordNotKnownIsReadAndWrittenAsItIs() {
        final Task task =
                task(
                        ",\"helpersEnded\":[{\"name\":\"gate\",\"endedBy\":\"helper_memory_limit\"},"
                                + "{\"name\":\"other\",\"endedBy\":\"later\"}]");

        assertThat(task.helpersEnded())
                .as("both, in their order")
                .isEqualTo(
                        List.of(
                                new HelperEnded("gate", "helper_memory_limit"),
                                new HelperEnded("other", "later")));
        assertThat(Task.read(task.toDocument()).orThrow()).as("written back").isEqualTo(task);
    }

    @Test
    void aTaskWithoutTheListIsReadAsOneOfWhichNothingIsKnown() {
        assertThat(task("").helpersEnded()).as("absent, not empty").isNull();
        assertThat(task("").toDocument()).as("not written").doesNotContainKey("helpersEnded");
    }
}
