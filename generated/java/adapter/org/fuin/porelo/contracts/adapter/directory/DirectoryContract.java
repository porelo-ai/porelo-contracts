package org.fuin.porelo.contracts.adapter.directory;

import java.util.List;
import org.fuin.porelo.contracts.base.Contract;
import org.fuin.porelo.contracts.base.Function;

/** The contract Directory 2.1. */
public final class DirectoryContract {

    /** Name, version and functions. */
    public static final Contract CONTRACT =
            new Contract(
                    "directory",
                    "Directory",
                    2,
                    1,
                    List.of(
                            new Function("profile", false, 0, List.of("Profile")),
                            new Function("keys", false, 0, List.of("Keys")),
                            new Function("membership", false, 0, List.of("Membership")),
                            new Function("reach", false, 0, List.of("Reach")),
                            new Function("repositories", false, 0, List.of("Repositories")),
                            new Function("installation", false, 0, List.of("Installation")),
                            new Function("revision", false, 0, List.of("Revision")),
                            new Function("reachable", false, 0, List.of("Reachable")),
                            new Function("host-keys", false, 1, List.of("HostKeys"))));

    private DirectoryContract() {
        throw new UnsupportedOperationException("Utility class");
    }
}
