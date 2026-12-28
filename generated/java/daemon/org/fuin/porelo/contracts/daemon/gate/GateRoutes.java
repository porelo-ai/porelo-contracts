package org.fuin.porelo.contracts.daemon.gate;

import org.fuin.porelo.contracts.http.Allowed;
import org.fuin.porelo.contracts.http.Guard;
import org.fuin.porelo.contracts.http.OperationRoutes;

/** The routes of Gate. */
public final class GateRoutes {

    private GateRoutes() {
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
            final GateServer server,
            final java.util.function.Function<Operation, Allowed> allowed,
            final Guard<Operation> guard) {
        return OperationRoutes.of(
                GateContract.CONTRACT,
                Operation.class,
                allowed,
                guard,
                operation ->
                        switch (operation) {
                            case ADAPTERS ->
                                    OperationRoutes.Binding.of(
                                            AdaptersRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.adapters(
                                                                    call.as(
                                                                            AdaptersRequest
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
                            case ARRIVALS ->
                                    OperationRoutes.Binding.of(
                                            ArrivalsRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.arrivals(
                                                                    call.as(
                                                                            ArrivalsRequest
                                                                                    .class))));
                            case BEGIN_RUN ->
                                    OperationRoutes.Binding.of(
                                            BeginRunRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.beginRun(
                                                                    call.as(
                                                                            BeginRunRequest
                                                                                    .class))));
                            case COMMENT ->
                                    OperationRoutes.Binding.of(
                                            CommentRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.comment(
                                                                    call.as(
                                                                            CommentRequest
                                                                                    .class))));
                            case COMMENTS ->
                                    OperationRoutes.Binding.of(
                                            CommentsRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.comments(
                                                                    call.as(
                                                                            CommentsRequest
                                                                                    .class))));
                            case CREDENTIAL_TRY_PUSH ->
                                    OperationRoutes.Binding.of(
                                            CredentialTryPushRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.credentialTryPush(
                                                                    call.as(
                                                                            CredentialTryPushRequest
                                                                                    .class))));
                            case DECIDE_ITEM ->
                                    OperationRoutes.Binding.of(
                                            DecideItemRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.decideItem(
                                                                    call.as(
                                                                            DecideItemRequest
                                                                                    .class))));
                            case EDIT_ITEM ->
                                    OperationRoutes.Binding.of(
                                            EditItemRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.editItem(
                                                                    call.as(
                                                                            EditItemRequest
                                                                                    .class))));
                            case HELD_ITEM_FILE ->
                                    OperationRoutes.Binding.of(
                                            HeldItemFileRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.heldItemFile(
                                                                    call.as(
                                                                            HeldItemFileRequest
                                                                                    .class))));
                            case HELD_ITEMS ->
                                    OperationRoutes.Binding.of(
                                            HeldItemsRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.heldItems(
                                                                    call.as(
                                                                            HeldItemsRequest
                                                                                    .class))));
                            case LANDED ->
                                    OperationRoutes.Binding.of(
                                            LandedRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.landed(
                                                                    call.as(LandedRequest.class))));
                            case PENDING ->
                                    OperationRoutes.Binding.of(
                                            PendingRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.pending(
                                                                    call.as(
                                                                            PendingRequest
                                                                                    .class))));
                            case PENDING_BUNDLE ->
                                    OperationRoutes.Binding.of(
                                            PendingBundleRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.pendingBundle(
                                                                    call.as(
                                                                            PendingBundleRequest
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
                            case PULL_REQUESTS_PAGE ->
                                    OperationRoutes.Binding.of(
                                            PullRequestsPageRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.pullRequestsPage(
                                                                    call.as(
                                                                            PullRequestsPageRequest
                                                                                    .class))));
                            case PUSH_TO_CENTRAL ->
                                    OperationRoutes.Binding.of(
                                            PushToCentralRequest::read,
                                            (call, answers) ->
                                                    server.pushToCentral(
                                                            call.as(PushToCentralRequest.class),
                                                            answers));
                            case REJECT ->
                                    OperationRoutes.Binding.of(
                                            RejectRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.reject(
                                                                    call.as(RejectRequest.class))));
                            case REPLY ->
                                    OperationRoutes.Binding.of(
                                            ReplyRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.reply(
                                                                    call.as(ReplyRequest.class))));
                            case RESOLVE_THREAD ->
                                    OperationRoutes.Binding.of(
                                            ResolveThreadRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.resolveThread(
                                                                    call.as(
                                                                            ResolveThreadRequest
                                                                                    .class))));
                            case REVIEW ->
                                    OperationRoutes.Binding.of(
                                            ReviewRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.review(
                                                                    call.as(ReviewRequest.class))));
                            case REVIEW_OPEN ->
                                    OperationRoutes.Binding.of(
                                            ReviewOpenRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.reviewOpen(
                                                                    call.as(
                                                                            ReviewOpenRequest
                                                                                    .class))));
                            case REVIEW_PAGE ->
                                    OperationRoutes.Binding.of(
                                            ReviewPageRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.reviewPage(
                                                                    call.as(
                                                                            ReviewPageRequest
                                                                                    .class))));
                            case REVIEW_SUMMARY ->
                                    OperationRoutes.Binding.of(
                                            ReviewSummaryRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.reviewSummary(
                                                                    call.as(
                                                                            ReviewSummaryRequest
                                                                                    .class))));
                            case SIGNED_MERGE_MAKE ->
                                    OperationRoutes.Binding.of(
                                            SignedMergeMakeRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.signedMergeMake(
                                                                    call.as(
                                                                            SignedMergeMakeRequest
                                                                                    .class))));
                            case SIGNED_MERGE_PREPARE ->
                                    OperationRoutes.Binding.of(
                                            SignedMergePrepareRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.signedMergePrepare(
                                                                    call.as(
                                                                            SignedMergePrepareRequest
                                                                                    .class))));
                            case VERIFY_COMMIT_SIGNATURE ->
                                    OperationRoutes.Binding.of(
                                            VerifyCommitSignatureRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.verifyCommitSignature(
                                                                    call.as(
                                                                            VerifyCommitSignatureRequest
                                                                                    .class))));
                            case WATCH_PULL_REQUESTS ->
                                    OperationRoutes.Binding.of(
                                            WatchPullRequestsRequest::read,
                                            (call, answers) ->
                                                    server.watchPullRequests(
                                                            call.as(WatchPullRequestsRequest.class),
                                                            answers));
                        });
    }
}
