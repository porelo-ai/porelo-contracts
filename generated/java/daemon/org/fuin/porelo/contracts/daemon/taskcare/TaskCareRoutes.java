package org.fuin.porelo.contracts.daemon.taskcare;

import org.fuin.porelo.contracts.http.Allowed;
import org.fuin.porelo.contracts.http.Guard;
import org.fuin.porelo.contracts.http.OperationRoutes;

/** The routes of TaskCare. */
public final class TaskCareRoutes {

    private TaskCareRoutes() {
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
            final TaskCareServer server,
            final java.util.function.Function<Operation, Allowed> allowed,
            final Guard<Operation> guard) {
        return OperationRoutes.of(
                TaskCareContract.CONTRACT,
                Operation.class,
                allowed,
                guard,
                operation ->
                        switch (operation) {
                            case IMAGE_SETTINGS ->
                                    OperationRoutes.Binding.of(
                                            ImageSettingsRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.imageSettings(
                                                                    call.as(
                                                                            ImageSettingsRequest
                                                                                    .class))));
                            case LABEL ->
                                    OperationRoutes.Binding.of(
                                            LabelRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.label(
                                                                    call.as(LabelRequest.class))));
                            case LIFT_STARTS_HOLD ->
                                    OperationRoutes.Binding.of(
                                            LiftStartsHoldRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.liftStartsHold(
                                                                    call.as(
                                                                            LiftStartsHoldRequest
                                                                                    .class))));
                            case PANIC ->
                                    OperationRoutes.Binding.of(
                                            PanicRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.panic(
                                                                    call.as(PanicRequest.class))));
                            case PREPARE ->
                                    OperationRoutes.Binding.of(
                                            PrepareRequest::read,
                                            (call, answers) ->
                                                    server.prepare(
                                                            call.as(PrepareRequest.class),
                                                            answers));
                            case REFRESH_TASK ->
                                    OperationRoutes.Binding.of(
                                            RefreshTaskRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.refreshTask(
                                                                    call.as(
                                                                            RefreshTaskRequest
                                                                                    .class))));
                            case WORK_HELD ->
                                    OperationRoutes.Binding.of(
                                            WorkHeldRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.workHeld(
                                                                    call.as(
                                                                            WorkHeldRequest
                                                                                    .class))));
                        });
    }
}
