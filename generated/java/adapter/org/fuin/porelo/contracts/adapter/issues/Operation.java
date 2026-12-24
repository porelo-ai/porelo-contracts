package org.fuin.porelo.contracts.adapter.issues;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;
import org.fuin.porelo.contracts.http.ContractOperation;

/** The calls of Issues. */
public enum Operation implements ContractOperation {
    /** Sends the file at path to the tracker as an attachment and answers its address. */
    ATTACH(
            "Attach",
            "attachments",
            true,
            false,
            "access",
            "board",
            "issue",
            "path",
            "name",
            "contentType"),
    /**
     * The poll, one call: runs the soft refresh (one quick check of the tracker, reads of only what
     * moved), then answers from the cache the issues whose cache time is after the token's time,
     * the issues that left after it, and a new token.
     */
    CHANGED_SINCE("ChangedSince", "read", true, false, "access", "board", "since"),
    /** The comments of one issue. */
    COMMENTS("Comments", "comments", true, false, "access", "board", "issue"),
    /** Never fails for what the tracker answers: every batch has its result. */
    EXECUTE("Execute", "execute", true, false, "access", "board", "batches", "withinMillis"),
    /** Writes an attachment of an issue into the file into and answers what it is. */
    FETCH("Fetch", "attachments", true, false, "access", "board", "issue", "url", "into"),
    /**
     * The issues named and, as related asks, those that stand to them; missing names the references
     * the tracker does not know.
     */
    ISSUES("Issues", "read", true, false, "access", "board", "refs", "related"),
    /** The labels of one scope, answered once. */
    LABELS("Labels", "labels", false, false, "access", "board", "scope"),
    /**
     * The hard refresh, for a person's reload alone: throws the cache away, reads every
     * repository's issues, the project's items with their values, the project fields and the
     * organization's issue field definitions anew into it, and answers the board as WholeBoard
     * does, with a token that is the cache time of that read.
     */
    RELOAD("Reload", "read", true, false, "access", "board"),
    /** What the board holds, answered once. */
    SCHEMA("Schema", "read", false, false, "access", "board"),
    /**
     * Every open issue of the board's scopes that is no item: the whole picture only, never a
     * change.
     */
    UNLISTED("Unlisted", "unlisted", true, false, "access", "board"),
    /**
     * WholeBoard and ChangedSince cover the board's items, the open issues of the board's scopes
     * that are no items, and the issues off the board that an item waits on; Issue.onBoard tells
     * them apart.
     */
    WHOLE_BOARD("WholeBoard", "read", true, false, "access", "board");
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
        return "Issues";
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
