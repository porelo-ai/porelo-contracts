package org.fuin.porelo.contracts.daemon.gate;

import java.util.List;
import org.fuin.porelo.contracts.base.Contract;
import org.fuin.porelo.contracts.base.Function;

/** The contract Gate 1.9. */
public final class GateContract {

    /** Name, version and functions. */
    public static final Contract CONTRACT =
            new Contract(
                    "gate",
                    "Gate",
                    1,
                    9,
                    List.of(
                            new Function(
                                    "Gate",
                                    true,
                                    0,
                                    List.of(
                                            "Adapters",
                                            "Approve",
                                            "Arrivals",
                                            "BeginRun",
                                            "Comment",
                                            "Comments",
                                            "CredentialTryPush",
                                            "DecideItem",
                                            "EditItem",
                                            "HeldItemFile",
                                            "HeldItems",
                                            "Landed",
                                            "Pending",
                                            "PendingBundle",
                                            "PullRequests",
                                            "PullRequestsPage",
                                            "PushToCentral",
                                            "Reject",
                                            "Reply",
                                            "ResolveThread",
                                            "Review",
                                            "ReviewOpen",
                                            "ReviewPage",
                                            "ReviewSummary",
                                            "SignedMergeMake",
                                            "SignedMergePrepare",
                                            "VerifyCommitSignature",
                                            "WatchPullRequests"))));

    private GateContract() {
        throw new UnsupportedOperationException("Utility class");
    }
}
