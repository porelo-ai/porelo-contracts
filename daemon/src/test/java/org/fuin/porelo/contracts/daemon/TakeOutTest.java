package org.fuin.porelo.contracts.daemon;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.function.Function;
import org.fuin.porelo.contracts.base.Json;
import org.fuin.porelo.contracts.daemon.taskcontrol.Task;
import org.fuin.porelo.contracts.daemon.taskfiles.FilesOfAnswer;
import org.fuin.porelo.contracts.daemon.taskfiles.FilesOfRequest;
import org.fuin.porelo.contracts.daemon.taskfiles.TakeOutAnswer;
import org.fuin.porelo.contracts.daemon.taskfiles.TakeOutRequest;
import org.junit.jupiter.api.Test;

/** Taking a file out of a task, and the list it is chosen from. */
class TakeOutTest {

    private static final String SHA =
            "9f86d081884c7d659a2feaa0c55ad015a3bf4f1b2b0b822cd15d6c15b0f00a08";

    /** Harm: a later part comes from another copy than the first, and the file is a mix of two. */
    @Test
    void aLaterPartNamesTheCopyOfTheFirst() {
        final Function<Object, Object> through =
                json -> TakeOutRequest.read(json).orThrow().toDocument();

        assertKept(
                "{\"task\":\"fix-1\",\"path\":\"/workspace/a.pdf\",\"accepted\":true,\"offset\":0}",
                through);
        assertKept(
                "{\"task\":\"fix-1\",\"path\":\"/workspace/a.pdf\",\"accepted\":true,"
                        + "\"offset\":2097152,\"copy\":\"c1\"}",
                through);
    }

    /** Harm: a request that says nothing of the reminder is read as one that accepts it. */
    @Test
    void aRequestThatSaysNothingOfTheReminderIsRefused() {
        assertThat(
                        TakeOutRequest.read(
                                        Json.parse(
                                                "{\"task\":\"fix-1\",\"path\":\"/a\",\"offset\":0}"))
                                .faults())
                .singleElement()
                .satisfies(fault -> assertThat(fault.toString()).contains("accepted"));
    }

    /** Harm: an empty file, or the end of one, is taken for a fault. */
    @Test
    void anEmptyPartIsAnAnswer() {
        assertKept(
                "{\"copy\":\"c1\",\"name\":\"a.pdf\",\"bytes\":0,\"sha256\":\"%s\",\"offset\":0,\"part\":\"\"}"
                        .formatted(SHA),
                json -> TakeOutAnswer.read(json).orThrow().toDocument());
    }

    /** Harm: a name the task made up is offered to be chosen, or a link looks like a plain file. */
    @Test
    void aListKeepsFoldersFilesLinksAndNamesNotToBeChosen() {
        assertKept(
                "{\"path\":\"/workspace\",\"parent\":\"/\",\"home\":\"/workspace\",\"entries\":["
                        + "{\"name\":\"a.pdf\",\"path\":\"/workspace/a.pdf\",\"folder\":false,"
                        + "\"link\":false,\"readable\":true,\"bytes\":7},"
                        + "{\"name\":\"lib\",\"path\":\"/workspace/lib\",\"folder\":true,"
                        + "\"link\":true,\"readable\":true},"
                        + "{\"name\":\"x\\uFFFDy\",\"folder\":false,\"link\":false,"
                        + "\"readable\":true,\"bytes\":1}],\"next\":1000}",
                json -> FilesOfAnswer.read(json).orThrow().toDocument());
        assertKept(
                "{\"task\":\"fix-1\"}", json -> FilesOfRequest.read(json).orThrow().toDocument());
        assertKept(
                "{\"task\":\"fix-1\",\"path\":\"/tmp\",\"hidden\":true,\"from\":1000}",
                json -> FilesOfRequest.read(json).orThrow().toDocument());
    }

    /** Harm: a client asks for a file the task does not let out, part by part. */
    @Test
    void aTaskSaysHowLargeAFileTakenOutMayBe() {
        final Task task = SilentTask.task("");

        assertThat(task.toDocument()).as("the row").containsKeys("handInLimit", "takeOutLimit");
    }

    private static void assertKept(final String json, final Function<Object, Object> through) {
        assertThat(through.apply(Json.parseExact(json)))
                .as("written back")
                .isEqualTo(Json.parseExact(json));
    }
}
