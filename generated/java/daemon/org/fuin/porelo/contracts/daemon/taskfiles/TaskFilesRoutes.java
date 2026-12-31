package org.fuin.porelo.contracts.daemon.taskfiles;

import org.fuin.porelo.contracts.http.Allowed;
import org.fuin.porelo.contracts.http.Guard;
import org.fuin.porelo.contracts.http.OperationRoutes;

/** The routes of TaskFiles. */
public final class TaskFilesRoutes {

    private TaskFilesRoutes() {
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
            final TaskFilesServer server,
            final java.util.function.Function<Operation, Allowed> allowed,
            final Guard<Operation> guard) {
        return OperationRoutes.of(
                TaskFilesContract.CONTRACT,
                Operation.class,
                allowed,
                guard,
                operation ->
                        switch (operation) {
                            case FILES_OF ->
                                    OperationRoutes.Binding.of(
                                            FilesOfRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.filesOf(
                                                                    call.as(
                                                                            FilesOfRequest
                                                                                    .class))));
                            case HAND_IN ->
                                    OperationRoutes.Binding.of(
                                            HandInRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.handIn(
                                                                    call.as(HandInRequest.class))));
                            case HAND_IN_FETCHED ->
                                    OperationRoutes.Binding.of(
                                            HandInFetchedRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.handInFetched(
                                                                    call.as(
                                                                            HandInFetchedRequest
                                                                                    .class))));
                            case HAND_INS ->
                                    OperationRoutes.Binding.of(
                                            HandInsRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.handIns(
                                                                    call.as(
                                                                            HandInsRequest
                                                                                    .class))));
                            case TAKE_BACK ->
                                    OperationRoutes.Binding.of(
                                            TakeBackRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.takeBack(
                                                                    call.as(
                                                                            TakeBackRequest
                                                                                    .class))));
                            case TAKE_OUT ->
                                    OperationRoutes.Binding.of(
                                            TakeOutRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.takeOut(
                                                                    call.as(
                                                                            TakeOutRequest
                                                                                    .class))));
                        });
    }
}
