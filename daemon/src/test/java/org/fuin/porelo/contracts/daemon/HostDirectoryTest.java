package org.fuin.porelo.contracts.daemon;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;
import org.fuin.porelo.contracts.base.Json;
import org.fuin.porelo.contracts.daemon.taskcontrol.HostDirectoryRefused;
import org.fuin.porelo.contracts.daemon.taskcontrol.StartRequest;
import org.fuin.porelo.contracts.daemon.taskcontrol.Task;
import org.junit.jupiter.api.Test;

/**
 * A directory of the host in a task: asked for at the start, refused, and told by the task's row.
 */
class HostDirectoryTest {

    /** Harm: a task starts without the directory, or the acceptance is lost on its way. */
    @Test
    void aStartCarriesTheDirectoryAndThatItsReminderWasAccepted() {
        final String json = "{\"hostDirectory\":\"/srv/exchange\",\"hostDirectoryAccepted\":true}";

        assertThat(Json.write(StartRequest.read(Json.parse(json)).orThrow().toDocument()))
                .as("written back")
                .isEqualTo(json);
    }

    /** Harm: a directory counts as accepted that nobody was reminded of. */
    @Test
    void aStartThatDoesNotSayItWasAcceptedIsNotReadAsAccepted() {
        final StartRequest request =
                StartRequest.read(Json.parse("{\"hostDirectory\":\"/srv/exchange\"}")).orThrow();

        assertThat(request.hostDirectoryAccepted()).as("the acceptance").isNotEqualTo(true);
        assertThat(request.toDocument())
                .as("written back")
                .isEqualTo(Map.of("hostDirectory", "/srv/exchange"));
    }

    @Test
    void aStartWithoutThemIsWrittenAsBefore() {
        assertThat(Json.write(StartRequest.read(Json.parse("{}")).orThrow().toDocument()))
                .isEqualTo("{}");
    }

    /** Harm: a client that makes a task anew loses its directory without a word. */
    @Test
    void aTaskWithADirectoryOneWithoutAndOneNotKnownAreToldApart() {
        final Task with =
                SilentTask.task(
                        ",\"hostDirectory\":{\"path\":\"/srv/exchange\","
                                + "\"place\":\"/porelo/exchange\",\"accepted\":\"2026-05-04T09:12:33Z\"}");
        final Task without = SilentTask.task(",\"hostDirectory\":{\"path\":\"\"}");
        final Task unknown = SilentTask.task("");

        assertThat(with.toDocument().get("hostDirectory"))
                .as("the directory written back")
                .isEqualTo(
                        Map.of(
                                "path", "/srv/exchange",
                                "place", "/porelo/exchange",
                                "accepted", "2026-05-04T09:12:33Z"));
        assertThat(without.toDocument().get("hostDirectory"))
                .as("none written back")
                .isEqualTo(Map.of("path", ""));
        assertThat(unknown.hostDirectory()).as("not known").isNull();
        assertThat(unknown.toDocument()).as("not known").doesNotContainKey("hostDirectory");
    }

    @Test
    void aRefusalCarriesThePathAndTheReason() {
        final HostDirectoryRefused refused = new HostDirectoryRefused("/srv/exchange", "REPLACED");

        assertThat(refused.path()).isEqualTo("/srv/exchange");
        assertThat(refused.reason()).hasToString("REPLACED");
    }
}
