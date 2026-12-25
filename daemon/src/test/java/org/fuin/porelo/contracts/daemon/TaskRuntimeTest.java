package org.fuin.porelo.contracts.daemon;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.fuin.porelo.contracts.daemon.taskcontrol.Task;
import org.junit.jupiter.api.Test;

/** Harm: a task of which nothing is known is shown as one that lacks no protection. */
class TaskRuntimeTest {

    @Test
    void aRuntimeAndAProtectionNotKnownAreReadAndWrittenAsTheyAre() {
        final Task task =
                SilentTask.task(",\"runtime\":\"later\",\"lacks\":[\"security_label\",\"moat\"]");

        assertThat(task.runtime()).as("the word as it is").isEqualTo("later");
        assertThat(task.lacks()).as("both").isEqualTo(List.of("security_label", "moat"));
        assertThat(Task.read(task.toDocument()).orThrow()).as("written back").isEqualTo(task);
    }

    @Test
    void lackingNothingDiffersFromNothingKnown() {
        final Task none = SilentTask.task(",\"runtime\":\"gvisor\",\"lacks\":[]");
        final Task before = SilentTask.task("");

        assertThat(none.lacks()).as("lacks none").isNotNull().isEmpty();
        assertThat(before.runtime()).as("nothing recorded").isNull();
        assertThat(before.lacks()).as("absent, not empty").isNull();
        assertThat(before.toDocument()).as("not written").doesNotContainKeys("runtime", "lacks");
    }
}
