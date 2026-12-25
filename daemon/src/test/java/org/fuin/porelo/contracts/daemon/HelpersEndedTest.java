package org.fuin.porelo.contracts.daemon;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.fuin.porelo.contracts.daemon.taskcontrol.HelperEnded;
import org.fuin.porelo.contracts.daemon.taskcontrol.Task;
import org.junit.jupiter.api.Test;

/** A task whose helpers ended for want of memory, and one of which nothing is known. */
class HelpersEndedTest {

    @Test
    void aHelperOfAWordNotKnownIsReadAndWrittenAsItIs() {
        final Task task =
                SilentTask.task(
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
        assertThat(SilentTask.task("").helpersEnded()).as("absent, not empty").isNull();
        assertThat(SilentTask.task("").toDocument())
                .as("not written")
                .doesNotContainKey("helpersEnded");
    }
}
