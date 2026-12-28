package org.fuin.porelo.contracts.daemon;

import static org.assertj.core.api.Assertions.assertThat;

import org.fuin.porelo.contracts.base.Json;
import org.fuin.porelo.contracts.daemon.setup.TakeOffAnswer;
import org.junit.jupiter.api.Test;

/** What stands before Porelo is taken off, as a program reads it that is older than the script. */
class TakeOffAnswerTest {

    /** Harm: what blocks the taking off is not shown, since this code does not know its word. */
    @Test
    void aKindNotKnownKeepsItsName() {
        final String json =
                "{\"v\":1,\"blocks\":[{\"kind\":\"later\",\"account\":\"anna\"}],\"lost\":[],"
                        + "\"goes\":[{\"kind\":\"source\"}],\"stays\":[],\"undo\":[\"ssh\"]}";

        final TakeOffAnswer answer = TakeOffAnswer.read(Json.parse(json)).orThrow();

        assertThat(answer.blocks())
                .singleElement()
                .satisfies(
                        blocking -> {
                            assertThat(blocking.kind()).isEqualTo("later");
                            assertThat(blocking.account()).isEqualTo("anna");
                        });
        assertThat(Json.write(answer.toDocument())).as("written back").isEqualTo(json);
    }

    /** Harm: a list left out is read as nothing that blocks. */
    @Test
    void anAnswerWithoutOneOfItsListsIsRefused() {
        final Object document =
                Json.parse("{\"v\":1,\"lost\":[],\"goes\":[],\"stays\":[],\"undo\":[]}");

        assertThat(TakeOffAnswer.read(document).faults())
                .singleElement()
                .satisfies(fault -> assertThat(fault.toString()).contains("blocks"));
    }
}
