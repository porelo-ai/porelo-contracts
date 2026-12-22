package org.fuin.porelo.contracts.adapter.review;

import org.fuin.porelo.contracts.http.Allowed;
import org.fuin.porelo.contracts.http.Guard;
import org.fuin.porelo.contracts.http.OperationRoutes;

/** The routes of Review. */
public final class ReviewRoutes {

    private ReviewRoutes() {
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
            final ReviewServer server,
            final java.util.function.Function<Operation, Allowed> allowed,
            final Guard<Operation> guard) {
        return OperationRoutes.of(
                ReviewContract.CONTRACT,
                Operation.class,
                allowed,
                guard,
                operation ->
                        switch (operation) {
                            case ACCOUNT ->
                                    OperationRoutes.Binding.of(
                                            AccountRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.account(
                                                                    call.as(
                                                                            AccountRequest
                                                                                    .class))));
                            case APPROVE ->
                                    OperationRoutes.Binding.of(
                                            ApproveRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.approve(
                                                                    call.as(
                                                                            ApproveRequest
                                                                                    .class))));
                            case CLOSE ->
                                    OperationRoutes.Binding.of(
                                            CloseRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.close(
                                                                    call.as(CloseRequest.class))));
                            case COMMENTS ->
                                    OperationRoutes.Binding.of(
                                            CommentsRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.comments(
                                                                    call.as(
                                                                            CommentsRequest
                                                                                    .class))));
                            case FORK ->
                                    OperationRoutes.Binding.of(
                                            ForkRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.fork(
                                                                    call.as(ForkRequest.class))));
                            case MERGE ->
                                    OperationRoutes.Binding.of(
                                            MergeRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.merge(
                                                                    call.as(MergeRequest.class))));
                            case OPEN_PULL_REQUEST ->
                                    OperationRoutes.Binding.of(
                                            OpenPullRequestRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.openPullRequest(
                                                                    call.as(
                                                                            OpenPullRequestRequest
                                                                                    .class))));
                            case POST ->
                                    OperationRoutes.Binding.of(
                                            PostRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.post(
                                                                    call.as(PostRequest.class))));
                            case PULL_REQUEST ->
                                    OperationRoutes.Binding.of(
                                            PullRequestRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.pullRequest(
                                                                    call.as(
                                                                            PullRequestRequest
                                                                                    .class))));
                            case PULL_REQUEST_OF ->
                                    OperationRoutes.Binding.of(
                                            PullRequestOfRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.pullRequestOf(
                                                                    call.as(
                                                                            PullRequestOfRequest
                                                                                    .class))));
                            case PULL_REQUESTS ->
                                    OperationRoutes.Binding.of(
                                            PullRequestsRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.pullRequests(
                                                                    call.as(
                                                                            PullRequestsRequest
                                                                                    .class))));
                            case RESOLVE ->
                                    OperationRoutes.Binding.of(
                                            ResolveRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.resolve(
                                                                    call.as(
                                                                            ResolveRequest
                                                                                    .class))));
                            case SIGN_IN ->
                                    OperationRoutes.Binding.of(
                                            SignInRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.signIn(
                                                                    call.as(SignInRequest.class))));
                        });
    }
}
