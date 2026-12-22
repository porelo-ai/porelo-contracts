package org.fuin.porelo.contracts.daemon.egress;

import org.fuin.porelo.contracts.http.Allowed;
import org.fuin.porelo.contracts.http.Guard;
import org.fuin.porelo.contracts.http.OperationRoutes;

/** The routes of Egress. */
public final class EgressRoutes {

    private EgressRoutes() {
        throw new UnsupportedOperationException("Utility class");
    }

    /**
     * Makes the routes.
     *
     * @param server What serves the calls.
     * @param allowed Whom each call answers.
     * @param guard What stands around every call.
     * @return The routes, with no cut.
     */
    public static OperationRoutes<Operation> of(
            final EgressServer server,
            final java.util.function.Function<Operation, Allowed> allowed,
            final Guard<Operation> guard) {
        return OperationRoutes.of(
                EgressContract.CONTRACT,
                Operation.class,
                allowed,
                guard,
                operation ->
                        switch (operation) {
                            case DECIDE ->
                                    OperationRoutes.Binding.of(
                                            DecideRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.decide(
                                                                    call.as(DecideRequest.class))));
                            case EGRESS ->
                                    OperationRoutes.Binding.of(
                                            EgressRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.egress(
                                                                    call.as(EgressRequest.class))));
                            case NARROW_TASK ->
                                    OperationRoutes.Binding.of(
                                            NarrowTaskRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.narrowTask(
                                                                    call.as(
                                                                            NarrowTaskRequest
                                                                                    .class))));
                            case PROMPTS ->
                                    OperationRoutes.Binding.of(
                                            PromptsRequest::read,
                                            (call, answers) ->
                                                    server.prompts(
                                                            call.as(PromptsRequest.class),
                                                            answers));
                            case REACH ->
                                    OperationRoutes.Binding.of(
                                            ReachRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.reach(
                                                                    call.as(ReachRequest.class))));
                            case SET_CLEARANCE ->
                                    OperationRoutes.Binding.of(
                                            SetClearanceRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.setClearance(
                                                                    call.as(
                                                                            SetClearanceRequest
                                                                                    .class))));
                            case SET_EGRESS ->
                                    OperationRoutes.Binding.of(
                                            SetEgressRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.setEgress(
                                                                    call.as(
                                                                            SetEgressRequest
                                                                                    .class))));
                            case SETS ->
                                    OperationRoutes.Binding.of(
                                            SetsRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.sets(
                                                                    call.as(SetsRequest.class))));
                            case WIDEN_TASK ->
                                    OperationRoutes.Binding.of(
                                            WidenTaskRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.widenTask(
                                                                    call.as(
                                                                            WidenTaskRequest
                                                                                    .class))));
                        });
    }
}
