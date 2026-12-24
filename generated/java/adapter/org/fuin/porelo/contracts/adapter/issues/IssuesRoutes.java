package org.fuin.porelo.contracts.adapter.issues;

import org.fuin.porelo.contracts.http.Allowed;
import org.fuin.porelo.contracts.http.Guard;
import org.fuin.porelo.contracts.http.OperationRoutes;

/** The routes of Issues. */
public final class IssuesRoutes {

    private IssuesRoutes() {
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
            final IssuesServer server,
            final java.util.function.Function<Operation, Allowed> allowed,
            final Guard<Operation> guard) {
        return OperationRoutes.of(
                IssuesContract.CONTRACT,
                Operation.class,
                allowed,
                guard,
                operation ->
                        switch (operation) {
                            case ATTACH ->
                                    OperationRoutes.Binding.of(
                                            AttachRequest::read,
                                            (call, answers) ->
                                                    server.attach(
                                                            call.as(AttachRequest.class), answers));
                            case CHANGED_SINCE ->
                                    OperationRoutes.Binding.of(
                                            ChangedSinceRequest::read,
                                            (call, answers) ->
                                                    server.changedSince(
                                                            call.as(ChangedSinceRequest.class),
                                                            answers));
                            case COMMENTS ->
                                    OperationRoutes.Binding.of(
                                            CommentsRequest::read,
                                            (call, answers) ->
                                                    server.comments(
                                                            call.as(CommentsRequest.class),
                                                            answers));
                            case EXECUTE ->
                                    OperationRoutes.Binding.of(
                                            ExecuteRequest::read,
                                            (call, answers) ->
                                                    server.execute(
                                                            call.as(ExecuteRequest.class),
                                                            answers));
                            case FETCH ->
                                    OperationRoutes.Binding.of(
                                            FetchRequest::read,
                                            (call, answers) ->
                                                    server.fetch(
                                                            call.as(FetchRequest.class), answers));
                            case ISSUES ->
                                    OperationRoutes.Binding.of(
                                            IssuesRequest::read,
                                            (call, answers) ->
                                                    server.issues(
                                                            call.as(IssuesRequest.class), answers));
                            case LABELS ->
                                    OperationRoutes.Binding.of(
                                            LabelsRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.labels(
                                                                    call.as(LabelsRequest.class))));
                            case RELOAD ->
                                    OperationRoutes.Binding.of(
                                            ReloadRequest::read,
                                            (call, answers) ->
                                                    server.reload(
                                                            call.as(ReloadRequest.class), answers));
                            case SCHEMA ->
                                    OperationRoutes.Binding.of(
                                            SchemaRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.schema(
                                                                    call.as(SchemaRequest.class))));
                            case UNLISTED ->
                                    OperationRoutes.Binding.of(
                                            UnlistedRequest::read,
                                            (call, answers) ->
                                                    server.unlisted(
                                                            call.as(UnlistedRequest.class),
                                                            answers));
                            case WHOLE_BOARD ->
                                    OperationRoutes.Binding.of(
                                            WholeBoardRequest::read,
                                            (call, answers) ->
                                                    server.wholeBoard(
                                                            call.as(WholeBoardRequest.class),
                                                            answers));
                        });
    }
}
