package org.fuin.porelo.contracts.daemon.taskcontrol;

import org.fuin.porelo.contracts.http.Allowed;
import org.fuin.porelo.contracts.http.Guard;
import org.fuin.porelo.contracts.http.OperationRoutes;

/** The routes of TaskControl. */
public final class TaskControlRoutes {

    private TaskControlRoutes() {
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
            final TaskControlServer server,
            final java.util.function.Function<Operation, Allowed> allowed,
            final Guard<Operation> guard) {
        return OperationRoutes.of(
                TaskControlContract.CONTRACT,
                Operation.class,
                allowed,
                guard,
                operation ->
                        switch (operation) {
                            case AGENTS ->
                                    OperationRoutes.Binding.of(
                                            AgentsRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.agents(
                                                                    call.as(AgentsRequest.class))));
                            case CAN_START ->
                                    OperationRoutes.Binding.of(
                                            CanStartRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.canStart(
                                                                    call.as(
                                                                            CanStartRequest
                                                                                    .class))));
                            case CHECKOUT_PULL_REQUESTS ->
                                    OperationRoutes.Binding.of(
                                            CheckoutPullRequestsRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.checkoutPullRequests(
                                                                    call.as(
                                                                            CheckoutPullRequestsRequest
                                                                                    .class))));
                            case CLOSE_VIEW ->
                                    OperationRoutes.Binding.of(
                                            CloseViewRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.closeView(
                                                                    call.as(
                                                                            CloseViewRequest
                                                                                    .class))));
                            case DESCRIBE ->
                                    OperationRoutes.Binding.of(
                                            DescribeRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.describe(
                                                                    call.as(
                                                                            DescribeRequest
                                                                                    .class))));
                            case INFO ->
                                    OperationRoutes.Binding.of(
                                            InfoRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.info(
                                                                    call.as(InfoRequest.class))));
                            case LIST ->
                                    OperationRoutes.Binding.of(
                                            ListRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.list(
                                                                    call.as(ListRequest.class))));
                            case PROJECTS ->
                                    OperationRoutes.Binding.of(
                                            ProjectsRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.projects(
                                                                    call.as(
                                                                            ProjectsRequest
                                                                                    .class))));
                            case REMOVE ->
                                    OperationRoutes.Binding.of(
                                            RemoveRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.remove(
                                                                    call.as(RemoveRequest.class))));
                            case RESULT ->
                                    OperationRoutes.Binding.of(
                                            ResultRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.result(
                                                                    call.as(ResultRequest.class))));
                            case SCREEN ->
                                    OperationRoutes.Binding.of(
                                            ScreenRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.screen(
                                                                    call.as(ScreenRequest.class))));
                            case SHOW ->
                                    OperationRoutes.Binding.of(
                                            ShowRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.show(
                                                                    call.as(ShowRequest.class))));
                            case START ->
                                    OperationRoutes.Binding.of(
                                            StartRequest::read,
                                            (call, answers) ->
                                                    server.start(
                                                            call.as(StartRequest.class), answers));
                            case START_REVIEW ->
                                    OperationRoutes.Binding.of(
                                            StartReviewRequest::read,
                                            (call, answers) ->
                                                    server.startReview(
                                                            call.as(StartReviewRequest.class),
                                                            answers));
                            case STOP ->
                                    OperationRoutes.Binding.of(
                                            StopRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.stop(
                                                                    call.as(StopRequest.class))));
                            case STOP_START ->
                                    OperationRoutes.Binding.of(
                                            StopStartRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.stopStart(
                                                                    call.as(
                                                                            StopStartRequest
                                                                                    .class))));
                            case TAIL ->
                                    OperationRoutes.Binding.of(
                                            TailRequest::read,
                                            (call, answers) ->
                                                    server.tail(
                                                            call.as(TailRequest.class), answers));
                            case WATCH ->
                                    OperationRoutes.Binding.of(
                                            WatchRequest::read,
                                            (call, answers) ->
                                                    server.watch(
                                                            call.as(WatchRequest.class), answers));
                        });
    }
}
