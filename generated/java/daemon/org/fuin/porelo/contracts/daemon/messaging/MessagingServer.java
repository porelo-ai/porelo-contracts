package org.fuin.porelo.contracts.daemon.messaging;

import java.io.IOException;
import org.fuin.porelo.contracts.http.Answers;
import org.fuin.porelo.contracts.http.Call;

/** What serves Messaging. */
public interface MessagingServer {
    /**
     * Every message a person may be asked to decide about, as it stands now - for an interface that
     * starts after a message was held, which the live stream alone would show as "nothing needs
     * you".
     *
     * <p>Found exactly as ReadHeld and Release find a message, so the list, the reading and the
     * decision cannot disagree. Without what the messages say: reading one is a person's deliberate
     * act, through ReadHeld. held, refused-by-filter and refused-by-porelo wait for a decision;
     * refused-by-person and unchecked are listed because they are still there, and neither can be
     * sent.
     *
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    HeldAnswer held(Call<HeldRequest> call) throws IOException;

    /**
     * Lets a person into one conversation of a project with an account made for them; a person who
     * has joined already is MemberExists. Answered once: the login is in this reply and nowhere
     * else, never kept.
     *
     * <p>'login' is built from the transport's answer: homeserver, user and room, and port when the
     * homeserver is on this machine's loopback - a client elsewhere then forwards that port (ssh -L
     * port:127.0.0.1:port) before its client reaches the server. 'shown' is what a terminal prints,
     * and the only place a password appears.
     *
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    JoinMessagesAnswer joinMessages(Call<JoinMessagesRequest> call) throws IOException;

    /**
     * This machine's message key, for an interface that writes its machine-signers line into a
     * project itself. It signs no message any more: a task signs with its own certified key, and
     * nothing reads machine-signers.
     *
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    MessageKeyAnswer messageKey(Call<MessageKeyRequest> call) throws IOException;

    /**
     * Who has joined one conversation of a project, by the name join was given.
     *
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    MessageMembersAnswer messageMembers(Call<MessageMembersRequest> call) throws IOException;

    /**
     * Holds a peer or releases it, in one conversation of the project: for every task of it,
     * including tasks started later, and for no task of another conversation.
     *
     * <p>A mode is not set here: the project's project.yml sets it once, for every task, and a
     * 'mode' given here fails with a message that says where.
     *
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    ModerateAnswer moderate(Call<ModerateRequest> call) throws IOException;

    /**
     * The peers this task may address, and what a person decided about each: the project file's,
     * and the project's other running tasks when it has a conversation (address
     * '&lt;transport&gt;:', trust vouched).
     *
     * <p>Two things at once because they are read together: the project says who may be addressed,
     * and the mailbox says whether anything currently goes there. An interface that showed only the
     * first would show a peer as available while every message to it waits.
     *
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    PeersAnswer peers(Call<PeersRequest> call) throws IOException;

    /**
     * Reads one message a person is asked to decide about, in full, so they decide about what it
     * says rather than releasing it unread: a held one, one the filter refused, or one it could not
     * check.
     *
     * <p>Looked up exactly as Release looks it up. A refused message holds what was refused,
     * secrets included, and is shown to the person asking - at the operator's word, so a person can
     * still decide to deliver it. It is never in the stream or the record, which stay without
     * content.
     *
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    ReadHeldAnswer readHeld(Call<ReadHeldRequest> call) throws IOException;

    /**
     * Releases one held message, or refuses it for good - or, for one the filter refused, delivers
     * it after all, or keeps it refused as a person's decision.
     *
     * <p>Released or refused, never edited: what the record shows a task said has to be what the
     * task said. A refused message delivered after all goes straight to its transport, never
     * through the filter's accepted directory, and the record says it went despite the filter. An
     * external peer's own filter checks it again. What a person refused for good, and what the
     * filter could not check, is never sent.
     *
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    ReleaseAnswer release(Call<ReleaseRequest> call) throws IOException;

    /**
     * Reads the room of one conversation through its transport without setting it up or changing
     * membership. An existing empty room returns members: []; no configured or set-up room is
     * NoRoom. NoTransport means no installed transport offers members. HomeserverUnreachable is
     * exit 75; missing settings or secrets (78) and malformed answers (76) are ConversationRefused.
     * This operator-facing query is never offered through a task's MCP socket. A transport's answer
     * may hold 16 MiB, a reply one of 8 MiB: when the members do not fit, members holds the first
     * of them, paged says how many there are, and RoomMembersPage gives the rest of this same
     * reading. Absent when every member is here.
     *
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    RoomMembersAnswer roomMembers(Call<RoomMembersRequest> call) throws IOException;

    /**
     * The rest of a RoomMembers reading that did not fit its reply, page by page: putting the pages
     * after the first reply gives the members whole, in their order, each once. Each page fits one
     * message. Never offered through a task's MCP socket, as RoomMembers is not.
     *
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    RoomMembersPageAnswer roomMembersPage(Call<RoomMembersPageRequest> call) throws IOException;

    /**
     * Writes a person's own message into a conversation.
     *
     * <p>It lands in the outbox and goes out through the filter like any other message: a person is
     * not a reason to skip the check. What differs is the role, which says a person wrote it.
     *
     * <p>NoSuchPeer when the project has no conversation and no peer of that name - nothing would
     * carry it.
     *
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    SayAnswer say(Call<SayRequest> call) throws IOException;

    /**
     * Every mailbox on this machine, as it moves. Streaming only, as Prompts is.
     *
     * <p>The events come from each task's record, which is written as things happen. There is no
     * second copy of the conversation to disagree with it, and an entry never carries what a
     * message said - a stream that quoted refused messages would be a second copy of exactly what
     * was refused.
     *
     * <p>Live only: it says what happens from the moment a client listens, and replays nothing.
     * What is already waiting for a person when a client starts is Held.
     *
     * @param call The call.
     * @param answers Where its answers go.
     * @throws IOException If it cannot be answered.
     */
    void talk(Call<TalkRequest> call, Answers<? super TalkAnswer> answers) throws IOException;

    /**
     * Puts a person's own words straight into a task's inbox, where its agent reads - to the task
     * itself, where Say speaks for a person to a peer. It carries role ROLE_USER and metadata from
     * "person"; it never leaves the machine, so it is neither signed nor filtered.
     *
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    TellAnswer tell(Call<TellRequest> call) throws IOException;
}
