package org.fuin.porelo.contracts.adapter;

import static org.assertj.core.api.Assertions.assertThat;

import org.fuin.porelo.contracts.adapter.ecosystem.DetectAnswer;
import org.fuin.porelo.contracts.base.Json;
import org.fuin.porelo.contracts.base.Reading;
import org.junit.jupiter.api.Test;

/** Harm: an adapter's proposal of a view costs the repository everything else it recognized. */
class ViewFindingTest {

    @Test
    void aProposedViewIsReadAndWrittenBack() {
        final Reading<DetectAnswer> reading =
                DetectAnswer.read(
                        Json.parseExact(
                                """
                                {"findings":[{"part":"VIEW","key":"browser","value":"true","file":"web/index.html",
                                 "line":0,"origin":"CHECKOUT","unknown":false,"note":""}],
                                 "unplaced":[],"kind":{"key":"flutter","name":"Flutter"},"tools":[]}"""));

        assertThat(reading.faults()).as("why the answer is refused").isEmpty();
        final DetectAnswer answer = reading.orThrow();
        assertThat(answer.findings())
                .singleElement()
                .satisfies(
                        finding -> {
                            assertThat(finding.part().name()).as("its part").isEqualTo("VIEW");
                            assertThat(finding.value()).as("with a browser").isEqualTo("true");
                        });
        assertThat(DetectAnswer.read(answer.toDocument()).orThrow())
                .as("written back")
                .isEqualTo(answer);
    }
}
