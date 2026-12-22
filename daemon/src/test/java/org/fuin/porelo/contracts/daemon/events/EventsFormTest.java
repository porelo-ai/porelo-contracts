package org.fuin.porelo.contracts.daemon.events;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Set;
import org.fuin.porelo.contracts.base.Fault;
import org.fuin.porelo.contracts.base.Json;
import org.fuin.porelo.contracts.http.Allowed;
import org.fuin.porelo.contracts.http.Call;
import org.fuin.porelo.contracts.http.Guard;
import org.fuin.porelo.contracts.http.OperationRoutes;
import org.junit.jupiter.api.Test;

class EventsFormTest {

    private static final Event EVENT =
            new Event("2026-10-28T03:00:00Z", "approved", "p", "", "secret", "h", "");

    private static final EventsServer SERVER =
            new EventsServer() {
                @Override
                public EventsAnswer events(final Call<EventsRequest> call) {
                    return new EventsAnswer(List.of(EVENT));
                }

                @Override
                public VerifyEventsAnswer verifyEvents(final Call<VerifyEventsRequest> call) {
                    return VerifyEventsAnswer.builder().build();
                }
            };

    @Test
    void anAnswerComesBackAsItWasWritten() {
        final EventsAnswer answer = new EventsAnswer(List.of(EVENT));

        assertThat(EventsAnswer.read(Json.parseExact(answer.toJson())).orThrow())
                .as("the record read from its own JSON")
                .isEqualTo(answer);
        assertThat(answer + " " + EVENT).as("no value").doesNotContain("secret");
    }

    @Test
    void aFaultInAListIsNamedByItsPlace() {
        assertThat(EventsAnswer.read(Json.parseExact("{\"events\":[{\"at\":1}]}")).faults())
                .as("the entry's own place")
                .contains(new Fault("events[0].at", Fault.Kind.WRONG_TYPE));
    }

    @Test
    void aCutHoldsAtTheNextCall() {
        final java.util.concurrent.atomic.AtomicReference<Set<Operation>> offered =
                new java.util.concurrent.atomic.AtomicReference<>(Set.of(Operation.EVENTS));
        final OperationRoutes<Operation> routes =
                EventsRoutes.of(SERVER, operation -> Allowed.OWNER, Guard.none())
                        .only(offered::get);

        assertThat(routes.route("VerifyEvents")).as("cut away").isEmpty();
        offered.set(Set.of(Operation.VERIFY_EVENTS));
        assertThat(routes.route("VerifyEvents")).as("offered since the change").isPresent();
        assertThat(routes.route("Events")).as("cut since the change").isEmpty();
    }
}
