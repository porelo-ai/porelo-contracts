package org.fuin.porelo.contracts.daemon.machine;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;
import org.fuin.porelo.contracts.http.ContractOperation;

/** The calls of Machine. */
public enum Operation implements ContractOperation {
    /**
     * The person's own decisions about how long something holds, from the account's config.yml as
     * porelod read it at its start: whole days, each 1 to 3650, never multiplied by a time factor.
     */
    ACCOUNT_SETTINGS("AccountSettings", "Machine", false, false),
    /**
     * A checkout on this machine: the branch it is on, "" when it is on none, and the address of
     * its remote origin without a credential, "" when it has none.
     */
    CHECKOUT("Checkout", "Machine", false, false, "path"),
    /** Whether this machine can actually run a task. */
    DOCTOR("Doctor", "Machine", false, false),
    /** The folders in one folder of this machine, one level, with the account's own rights. */
    FOLDER("Folder", "Machine", false, false, "path", "hidden", "from"),
    /**
     * What this machine carries of Porelo: the installation's kind and each feature's state, with
     * every holder of an installed feature.
     */
    INSTALLATION("Installation", "Machine", false, false),
    /**
     * The four factors this machine's time limits follow, from limits: in the account's config.yml,
     * as porelod read it at its start.
     */
    LIMITS("Limits", "Machine", false, false),
    /**
     * The methods an MCP client is never offered as tools, whatever their marker says: Porelo's own
     * hand-kept list, named one by one and never guessed from a name.
     */
    MCP_METHODS("McpMethods", "Machine", false, false),
    /** Which node answers here. */
    NODE("Node", "Machine", false, false),
    /** The daemon's own process, as the kernel shows it to that process. */
    PROCESS("Process", "Machine", false, false),
    /**
     * What porelo tighten changes, or would: everything Porelo left under the data and state
     * directories and ~/porelo/reviews that anyone but this account can read, write or enter.
     */
    TIGHTEN("Tighten", "Machine", false, false, "dryRun");
    private final String call;

    private final String function;

    private final boolean streams;

    private final boolean streamsOnly;

    private final Set<String> members;

    Operation(
            final String call,
            final String function,
            final boolean streams,
            final boolean streamsOnly,
            final String... members) {
        this.call = call;
        this.function = function;
        this.streams = streams;
        this.streamsOnly = streamsOnly;
        this.members = Collections.unmodifiableSet(new LinkedHashSet<>(Arrays.asList(members)));
    }

    @Override
    public String contract() {
        return "Machine";
    }

    @Override
    public String call() {
        return call;
    }

    @Override
    public String function() {
        return function;
    }

    @Override
    public boolean streams() {
        return streams;
    }

    @Override
    public boolean streamsOnly() {
        return streamsOnly;
    }

    @Override
    public Set<String> members() {
        return members;
    }
}
