package org.fuin.porelo.contracts.http;

/**
 * Kernel credentials and account authorization for one connection.
 *
 * @param uid The peer's user.
 * @param pid The peer's process.
 * @param sameUser Whether the peer is the server's own user.
 */
public record Peer(long uid, long pid, boolean sameUser) {}
