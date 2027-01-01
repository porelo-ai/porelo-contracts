package org.fuin.porelo.contracts.daemon;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.fuin.porelo.contracts.base.Json;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.UnreadableException;
import org.fuin.porelo.contracts.daemon.gate.HeldItem;
import org.fuin.porelo.contracts.daemon.gate.PendingPush;
import org.fuin.porelo.contracts.daemon.taskcontrol.Task;
import org.junit.jupiter.api.Test;

/** Harm: a task of which nobody said that it is weaker is shown as one with Porelo's protection. */
class TaskWeakerTest {

    private static final String PUSH =
            "{\"name\":\"a\",\"commit\":\"c\",\"subject\":\"\",\"waiting\":\"\",\"at\":\"\",\"fetch\":\"\"";

    private static final String ITEM =
            "{\"id\":\"i\",\"task\":\"a\",\"place\":\"p\",\"direction\":\"incoming\",\"destination\":\"a\","
                    + "\"operation\":\"comment\",\"commit\":\"c\",\"digest\":\"d\",\"at\":\"\",\"run\":1";

    @Test
    void aTaskThatDoesNotSayItCountsAsWeaker() {
        assertThat(SilentTask.task("").weaker()).as("left out").isTrue();
        assertThat(SilentTask.task(",\"weaker\":null").weaker()).as("null").isTrue();
        assertThat(SilentTask.task(",\"weaker\":false").weaker()).as("said").isFalse();
    }

    @Test
    void aWordThatIsNoTruthIsRefusedAndNotTakenAsLeftOut() {
        final Reading<Task> read =
                Task.read(
                        Json.parseExact(
                                SilentTask.document(
                                        ",\"certificateMeantToEnd\":false,\"weaker\":\"false\"")));

        assertThatThrownBy(read::orThrow).as("a text").isInstanceOf(UnreadableException.class);
    }

    @Test
    void aPushThatDoesNotSayItCountsAsWeaker() {
        assertThat(push("").weaker()).as("left out").isTrue();
        assertThat(push(",\"weaker\":false").weaker()).as("said").isFalse();
    }

    @Test
    void whatIsBuiltWithoutSayingItCountsAsWeaker() {
        final PendingPush built =
                PendingPush.builder()
                        .name("a")
                        .commit("c")
                        .subject("")
                        .waiting("")
                        .at("")
                        .fetch("")
                        .build();

        assertThat(built.weaker()).as("not set").isTrue();
        assertThat(built.toDocument()).as("written out").containsEntry("weaker", true);
    }

    @Test
    void whatWasReadIsWrittenBack() {
        final Task task = SilentTask.task(",\"weaker\":false");

        assertThat(Task.read(task.toDocument()).orThrow()).as("written back").isEqualTo(task);
    }

    @Test
    void anIncomingItemThatDoesNotSayItSaysNothing() {
        final HeldItem item = HeldItem.read(Json.parseExact(ITEM + "}")).orThrow();

        assertThat(item.weaker()).as("neither weaker nor not").isNull();
    }

    private static PendingPush push(final String more) {
        return PendingPush.read(Json.parseExact(PUSH + more + "}")).orThrow();
    }
}
