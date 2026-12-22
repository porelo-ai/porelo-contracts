package org.fuin.porelo.contracts.daemon.messaging;

import org.fuin.porelo.contracts.http.Allowed;
import org.fuin.porelo.contracts.http.Guard;
import org.fuin.porelo.contracts.http.OperationRoutes;

/** The routes of Messaging. */
public final class MessagingRoutes {

    private MessagingRoutes() {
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
            final MessagingServer server,
            final java.util.function.Function<Operation, Allowed> allowed,
            final Guard<Operation> guard) {
        return OperationRoutes.of(
                MessagingContract.CONTRACT,
                Operation.class,
                allowed,
                guard,
                operation ->
                        switch (operation) {
                            case HELD ->
                                    OperationRoutes.Binding.of(
                                            HeldRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.held(
                                                                    call.as(HeldRequest.class))));
                            case JOIN_MESSAGES ->
                                    OperationRoutes.Binding.of(
                                            JoinMessagesRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.joinMessages(
                                                                    call.as(
                                                                            JoinMessagesRequest
                                                                                    .class))));
                            case MESSAGE_KEY ->
                                    OperationRoutes.Binding.of(
                                            MessageKeyRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.messageKey(
                                                                    call.as(
                                                                            MessageKeyRequest
                                                                                    .class))));
                            case MESSAGE_MEMBERS ->
                                    OperationRoutes.Binding.of(
                                            MessageMembersRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.messageMembers(
                                                                    call.as(
                                                                            MessageMembersRequest
                                                                                    .class))));
                            case MODERATE ->
                                    OperationRoutes.Binding.of(
                                            ModerateRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.moderate(
                                                                    call.as(
                                                                            ModerateRequest
                                                                                    .class))));
                            case PEERS ->
                                    OperationRoutes.Binding.of(
                                            PeersRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.peers(
                                                                    call.as(PeersRequest.class))));
                            case READ_HELD ->
                                    OperationRoutes.Binding.of(
                                            ReadHeldRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.readHeld(
                                                                    call.as(
                                                                            ReadHeldRequest
                                                                                    .class))));
                            case RELEASE ->
                                    OperationRoutes.Binding.of(
                                            ReleaseRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.release(
                                                                    call.as(
                                                                            ReleaseRequest
                                                                                    .class))));
                            case ROOM_MEMBERS ->
                                    OperationRoutes.Binding.of(
                                            RoomMembersRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.roomMembers(
                                                                    call.as(
                                                                            RoomMembersRequest
                                                                                    .class))));
                            case ROOM_MEMBERS_PAGE ->
                                    OperationRoutes.Binding.of(
                                            RoomMembersPageRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.roomMembersPage(
                                                                    call.as(
                                                                            RoomMembersPageRequest
                                                                                    .class))));
                            case SAY ->
                                    OperationRoutes.Binding.of(
                                            SayRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.say(call.as(SayRequest.class))));
                            case TALK ->
                                    OperationRoutes.Binding.of(
                                            TalkRequest::read,
                                            (call, answers) ->
                                                    server.talk(
                                                            call.as(TalkRequest.class), answers));
                            case TELL ->
                                    OperationRoutes.Binding.of(
                                            TellRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.tell(
                                                                    call.as(TellRequest.class))));
                        });
    }
}
