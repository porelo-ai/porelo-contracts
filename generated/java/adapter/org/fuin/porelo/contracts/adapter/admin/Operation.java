package org.fuin.porelo.contracts.adapter.admin;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;
import org.fuin.porelo.contracts.http.ContractOperation;

/** The calls of Admin. */
public enum Operation implements ContractOperation {
    /** Adds a deploy key; one with the same key already there is answered as it is, added false. */
    ADD_DEPLOY_KEY(
            "AddDeployKey",
            "deploy-keys",
            false,
            false,
            "api",
            "token",
            "repository",
            "title",
            "key",
            "readOnly"),
    /**
     * Creates a repository in an organization, or answers the one already there (created false):
     * url its https address.
     */
    CREATE_REPOSITORY(
            "CreateRepository",
            "repository-create",
            false,
            false,
            "api",
            "token",
            "organization",
            "name",
            "private"),
    /**
     * A repository's deploy keys; every page is read, and a list the forge repeats or does not end
     * is Failed.
     */
    DEPLOY_KEYS("DeployKeys", "deploy-keys", false, false, "api", "token", "repository"),
    /** Removes a deploy key by id; one already gone is done. */
    REMOVE_DEPLOY_KEY(
            "RemoveDeployKey", "deploy-keys", false, false, "api", "token", "repository", "id");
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
        return "Admin";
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
