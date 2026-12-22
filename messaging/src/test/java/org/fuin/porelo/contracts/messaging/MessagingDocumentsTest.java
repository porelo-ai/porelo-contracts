package org.fuin.porelo.contracts.messaging;

import static org.assertj.core.api.Assertions.assertThat;

import org.fuin.porelo.contracts.base.Fault;
import org.fuin.porelo.contracts.base.Json;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.messaging.filter.Finding;
import org.fuin.porelo.contracts.messaging.filter.Refusal;
import org.fuin.porelo.contracts.messaging.filter.Verdict;
import org.fuin.porelo.contracts.messaging.transport.DescribeAnswer;
import org.junit.jupiter.api.Test;

/** What a transport and a filter print, from versions older and newer than this one. */
class MessagingDocumentsTest {

    private static Reading<DescribeAnswer> describe(final String more) {
        return DescribeAnswer.read(
                Json.parseExact("{\"adapter\":\"a\",\"services\":[]" + more + "}"));
    }

    private static Reading<Verdict> verdict(final String json) {
        return Verdict.read(Json.parseExact(json));
    }

    @Test
    void aVerdictWithNothingButWouldRejectIsRead() {
        assertThat(verdict("{\"wouldReject\":true}").orThrow().wouldReject())
                .as("a filter that only watches still says what it would refuse")
                .isTrue();
    }

    @Test
    void aWordOfANewerTransportOrFilterRefusesNothing() {
        assertThat(describe(",\"confirms\":\"telepathy\"").orThrow().confirms())
                .as("a transport that confirms in a new way still sends")
                .isEqualTo("telepathy");
        assertThat(
                        verdict(
                                        "{\"decision\":\"postpone\",\"findings\":[{\"severity\":\"dire\"}]}")
                                .orThrow()
                                .decision())
                .as("the word reaches the reader, who treats it as unknown")
                .isEqualTo("postpone");
    }

    @Test
    void aDescribeWhoseTakesIsNoListIsRefusedByItsNameAndReadWithoutIt() {
        assertThat(describe(",\"takes\":\"files\"").faults())
                .as("not taken as a transport that takes nothing")
                .containsExactly(new Fault("takes", Fault.Kind.WRONG_TYPE));
        assertThat(describe("").orThrow().takes()).as("left out").isNull();
    }

    @Test
    void aFindingOfAWrongTypeIsRefusedByItsNameAndReadWithoutIt() {
        assertThat(verdict("{\"findings\":[{\"ruleId\":\"r\"},{\"ruleId\":7}]}").faults())
                .as("a finding is never dropped in silence")
                .containsExactly(new Fault("findings[1].ruleId", Fault.Kind.WRONG_TYPE));
        assertThat(verdict("{\"findings\":[{\"ruleId\":\"r\"},{}]}").orThrow().findings())
                .as("a finding may lack its rule")
                .hasSize(2);
    }

    @Test
    void aFindingWithoutAPlaceSaysMinusOne() {
        assertThat(
                        verdict("{\"findings\":[{\"partIndex\":-1,\"start\":-1,\"end\":-1}]}")
                                .orThrow()
                                .findings())
                .containsExactly(Finding.builder().partIndex(-1L).start(-1L).end(-1L).build());
    }

    @Test
    void aMessageThatCouldNotBeProcessedIsNoVerdictAndAVerdictIsNoRefusal() {
        final String refusal =
                "{\"decision\":\"reject\",\"rejectionKind\":\"unprocessable\",\"reason\":\"r\"}";
        final String verdict = "{\"decision\":\"accept\",\"mode\":\"enforce\"}";

        assertThat(Refusal.read(Json.parseExact(refusal)).orThrow().rejectionKind())
                .isEqualTo("unprocessable");
        assertThat(Refusal.read(Json.parseExact(verdict)).faults())
                .as("a verdict taken as a refusal would hold a clean message back")
                .containsExactly(new Fault("rejectionKind", Fault.Kind.MISSING));
        assertThat(verdict(refusal).unknown())
                .as("read as a verdict it shows a member no verdict has")
                .containsOnly("");
        assertThat(verdict(verdict).orThrow().decision()).isEqualTo("accept");
    }
}
