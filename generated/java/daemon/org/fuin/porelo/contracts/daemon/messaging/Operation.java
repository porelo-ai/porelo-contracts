package org.fuin.porelo.contracts.daemon.messaging;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;
import org.fuin.porelo.contracts.http.ContractOperation;

/** The calls of Messaging. */
public enum Operation implements ContractOperation {
    /**
     * Every message a person may be asked to decide about, as it stands now - for an interface that
     * starts after a message was held, which the live stream alone would show as "nothing needs
     * you".
     */
    HELD("Held", "Messaging", false, false, "task"),
    /**
     * Lets a person into one conversation of a project with an account made for them; a person who
     * has joined already is MemberExists.
     */
    JOIN_MESSAGES("JoinMessages", "Messaging", false, false, "project", "conversation", "person"),
    /**
     * This machine's message key, for an interface that writes its machine-signers line into a
     * project itself.
     */
    MESSAGE_KEY("MessageKey", "Messaging", false, false),
    /** Who has joined one conversation of a project, by the name join was given. */
    MESSAGE_MEMBERS("MessageMembers", "Messaging", false, false, "project", "conversation"),
    /**
     * Holds a peer or releases it, in one conversation of the project: for every task of it,
     * including tasks started later, and for no task of another conversation.
     */
    MODERATE("Moderate", "Messaging", false, false, "task", "project", "name", "held", "mode"),
    /**
     * The peers this task may address, and what a person decided about each: the project file's,
     * and the project's other running tasks when it has a conversation (address
     * '&lt;transport&gt;:', trust vouched).
     */
    PEERS("Peers", "Messaging", false, false, "task", "project"),
    /**
     * Reads one message a person is asked to decide about, in full, so they decide about what it
     * says rather than releasing it unread: a held one, one the filter refused, or one it could not
     * check.
     */
    READ_HELD("ReadHeld", "Messaging", false, false, "task", "id"),
    /**
     * Releases one held message, or refuses it for good - or, for one the filter refused, delivers
     * it after all, or keeps it refused as a person's decision.
     */
    RELEASE("Release", "Messaging", false, false, "task", "id", "refuse", "reason"),
    /**
     * Reads the room of one conversation through its transport without setting it up or changing
     * membership.
     */
    ROOM_MEMBERS("RoomMembers", "Messaging", false, false, "project", "conversation"),
    /**
     * The rest of a RoomMembers reading that did not fit its reply, page by page: putting the pages
     * after the first reply gives the members whole, in their order, each once.
     */
    ROOM_MEMBERS_PAGE("RoomMembersPage", "Messaging", false, false, "project", "reading", "from"),
    /** Writes a person's own message into a conversation. */
    SAY("Say", "Messaging", false, false, "task", "peer", "kind", "text", "context"),
    /** Every mailbox on this machine, as it moves. */
    TALK("Talk", "Messaging", true, true),
    /**
     * Puts a person's own words straight into a task's inbox, where its agent reads - to the task
     * itself, where Say speaks for a person to a peer.
     */
    TELL("Tell", "Messaging", false, false, "task", "text");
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
        return "Messaging";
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
