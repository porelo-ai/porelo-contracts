package org.fuin.porelo.contracts.messaging;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.fuin.porelo.contracts.base.Function;
import org.fuin.porelo.contracts.base.Json;
import org.fuin.porelo.contracts.messaging.filter.FilterContract;
import org.fuin.porelo.contracts.messaging.filter.Verdict;
import org.fuin.porelo.contracts.messaging.transport.TransportContract;
import org.junit.jupiter.api.Test;

class MessagingContractsTest {

    @Test
    void eachProgramIsFoundByTheServiceItsDescribeNames() {
        assertThat(TransportContract.CONTRACT.service()).isEqualTo("transport");
        assertThat(FilterContract.CONTRACT.service()).isEqualTo("filter");
        assertThat(FilterContract.CONTRACT.version()).isEqualTo("1.0");
        assertThat(FilterContract.CONTRACT.functions())
                .extracting(Function::mandatory)
                .as("a filter that lacks one of the three would let messages through unread")
                .isEqualTo(List.of(true, true, true));
    }

    @Test
    void aVerdictWithAnUnknownMemberIsStillRead() {
        assertThat(Verdict.read(Json.parse("{\"later\":true}")).faults())
                .as("a newer filter's member must not turn a verdict unreadable")
                .isEmpty();
    }
}
