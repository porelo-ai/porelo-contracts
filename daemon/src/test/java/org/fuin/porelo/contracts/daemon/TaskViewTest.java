package org.fuin.porelo.contracts.daemon;

import static org.assertj.core.api.Assertions.assertThat;

import org.fuin.porelo.contracts.daemon.taskcontrol.Task;
import org.junit.jupiter.api.Test;

/** Harm: a task without a view is shown as one whose view is closed, and offers to open it. */
class TaskViewTest {

    @Test
    void aViewIsReadAndWrittenOpenOrNot() {
        for (final boolean open : new boolean[] {true, false}) {
            final Task task = SilentTask.task(",\"view\":{\"open\":" + open + "}");

            assertThat(task.view().open()).as("whether one is open").isEqualTo(open);
            assertThat(Task.read(task.toDocument()).orThrow()).as("written back").isEqualTo(task);
        }
    }

    @Test
    void aTaskWithoutAViewSaysNothingOfIt() {
        final Task task = SilentTask.task("");

        assertThat(task.view()).as("absent, not closed").isNull();
        assertThat(task.toDocument()).as("not written").doesNotContainKey("view");
    }
}
