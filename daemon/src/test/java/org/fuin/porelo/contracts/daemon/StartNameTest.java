package org.fuin.porelo.contracts.daemon;

import static org.assertj.core.api.Assertions.assertThat;

import org.fuin.porelo.contracts.base.Json;
import org.fuin.porelo.contracts.daemon.taskcontrol.StartRequest;
import org.fuin.porelo.contracts.daemon.taskcontrol.Task;
import org.junit.jupiter.api.Test;

/** The name a person is shown for a task, and whether its work ends with its certificate. */
class StartNameTest {

    /** Harm: the name is lost on its way, and the person sees a task without one. */
    @Test
    void aStartCarriesItsNameAndThatItsCertificateIsMeantToEnd() {
        final StartRequest request =
                StartRequest.read(
                                Json.parse(
                                        "{\"certifiedAhead\":\"analysis\","
                                                + "\"display\":\"Analysis of the shop\","
                                                + "\"certificateMeantToEnd\":true}"))
                        .orThrow();

        assertThat(request.toDocument())
                .as("written back")
                .containsEntry("display", "Analysis of the shop")
                .containsEntry("certificateMeantToEnd", true);
    }

    @Test
    void aStartWithoutThemSaysNothingOfThem() {
        assertThat(StartRequest.read(Json.parse("{}")).orThrow().toDocument())
                .as("not written")
                .doesNotContainKeys("display", "certificateMeantToEnd");
    }

    @Test
    void aTaskSaysThatItsCertificateIsMeantToEnd() {
        final Task task = SilentTask.task(",\"certificateMeantToEnd\":true");

        assertThat(task.toDocument())
                .as("written back")
                .containsEntry("certificateMeantToEnd", true);
    }

    /** Harm: a task that does not say it is taken for one that needs no further certificate. */
    @Test
    void aTaskThatDoesNotSaySoIsRefused() {
        assertThat(Task.read(Json.parse(SilentTask.document(""))).faults())
                .singleElement()
                .satisfies(fault -> assertThat(fault.toString()).contains("certificateMeantToEnd"));
    }
}
