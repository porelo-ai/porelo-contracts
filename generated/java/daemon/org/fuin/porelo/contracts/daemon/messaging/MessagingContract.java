package org.fuin.porelo.contracts.daemon.messaging;

import java.util.List;
import org.fuin.porelo.contracts.base.Contract;
import org.fuin.porelo.contracts.base.Function;

/** The contract Messaging 1.1. */
public final class MessagingContract {

    /** Name, version and functions. */
    public static final Contract CONTRACT =
            new Contract(
                    "messaging",
                    "Messaging",
                    1,
                    1,
                    List.of(
                            new Function(
                                    "Messaging",
                                    true,
                                    0,
                                    List.of(
                                            "Held",
                                            "JoinMessages",
                                            "MessageKey",
                                            "MessageMembers",
                                            "Moderate",
                                            "Peers",
                                            "ReadHeld",
                                            "Release",
                                            "RoomMembers",
                                            "RoomMembersPage",
                                            "Say",
                                            "Talk",
                                            "Tell"))));

    private MessagingContract() {
        throw new UnsupportedOperationException("Utility class");
    }
}
