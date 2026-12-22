package org.fuin.porelo.contracts.adapter.review;

import java.util.List;
import org.fuin.porelo.contracts.base.Contract;
import org.fuin.porelo.contracts.base.Function;

/** The contract Review 3.0. */
public final class ReviewContract {

    /** Name, version and functions. */
    public static final Contract CONTRACT =
            new Contract(
                    "review",
                    "Review",
                    3,
                    0,
                    List.of(
                            new Function(
                                    "read",
                                    true,
                                    0,
                                    List.of("Comments", "PullRequest", "PullRequestOf")),
                            new Function("open", false, 0, List.of("OpenPullRequest")),
                            new Function("comment", false, 0, List.of("Post")),
                            new Function("thread-open", false, 0, List.of("Post")),
                            new Function("thread-resolve", false, 0, List.of("Resolve")),
                            new Function("approve", false, 0, List.of("Approve")),
                            new Function("merge", false, 0, List.of("Merge")),
                            new Function("account", false, 0, List.of("Account")),
                            new Function("sign-in", false, 0, List.of("SignIn")),
                            new Function("list", false, 0, List.of("PullRequests")),
                            new Function("close", false, 0, List.of("Close")),
                            new Function("fork", false, 0, List.of("Fork"))));

    private ReviewContract() {
        throw new UnsupportedOperationException("Utility class");
    }
}
