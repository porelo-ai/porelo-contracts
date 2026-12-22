package org.fuin.porelo.contracts.http;

/**
 * Starts the threads this library accepts, serves, watches and connects on: platform threads,
 * always. A daemon that served on virtual ones once answered no call for four minutes, the cause
 * inferred, not measured, as a lost wake-up of the threads that watch the sockets of virtual ones
 * in a native image; and a connect on a virtual thread refuses at once where a full backlog should
 * be waited for.
 */
final class ServingThreads {

    private ServingThreads() {
        throw new UnsupportedOperationException("Utility class");
    }

    /**
     * Starts a platform daemon thread.
     *
     * @param name The thread's name, which a thread dump shows.
     * @param work What it does.
     * @return The thread.
     */
    static Thread start(final String name, final Runnable work) {
        return Thread.ofPlatform().daemon().name(name).start(work);
    }
}
