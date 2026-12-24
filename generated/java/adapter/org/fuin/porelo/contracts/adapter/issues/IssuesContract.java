package org.fuin.porelo.contracts.adapter.issues;

import java.util.List;
import org.fuin.porelo.contracts.base.Contract;
import org.fuin.porelo.contracts.base.Function;

/** The contract Issues 2.2. */
public final class IssuesContract {

    /** Name, version and functions. */
    public static final Contract CONTRACT =
            new Contract(
                    "issues",
                    "Issues",
                    2,
                    2,
                    List.of(
                            new Function(
                                    "read",
                                    true,
                                    0,
                                    List.of(
                                            "ChangedSince",
                                            "Issues",
                                            "Reload",
                                            "Schema",
                                            "WholeBoard")),
                            new Function("unlisted", false, 0, List.of("Unlisted")),
                            new Function("comments", false, 0, List.of("Comments")),
                            new Function("labels", false, 0, List.of("Labels")),
                            new Function("execute", false, 0, List.of("Execute")),
                            new Function("attachments", false, 2, List.of("Attach", "Fetch"))));

    private IssuesContract() {
        throw new UnsupportedOperationException("Utility class");
    }
}
