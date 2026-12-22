package org.fuin.porelo.contracts.http;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;
import org.junit.jupiter.api.Test;

/** What an error says of itself where a log may keep it. */
class ContractExceptionTest {

    @Test
    void itsMessageHoldsNothingTheSenderPutIntoItsParameters() {
        final var error = new ContractException("Failed", 500, Map.of("s3cret", "s3cret"));

        assertThat(error)
                .as("a parameter's name is the sender's as much as its value")
                .hasToString(ContractException.class.getName() + ": Failed (500)");
    }
}
