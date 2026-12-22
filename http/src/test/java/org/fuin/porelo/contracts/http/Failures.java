package org.fuin.porelo.contracts.http;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.fuin.porelo.contracts.http.CallFailedException.Why;

/** What the client's tests say of a call that failed. */
final class Failures {

    private Failures() {}

    static CallFailedException failed(final ThrowingCallable call) {
        final Throwable thrown = catchThrowable(call);
        assertThat(thrown).isInstanceOf(CallFailedException.class);
        return (CallFailedException) thrown;
    }

    static void assertFailed(final ThrowingCallable call, final Why why, final boolean written) {
        final CallFailedException failure = failed(call);
        assertThat(failure.why()).as("%s", failure.toString()).isEqualTo(why);
        assertThat(failure.written()).as("written").isEqualTo(written);
        assertThat(failure.status()).as("status").isNull();
    }

    static void assertFailed(
            final ThrowingCallable call, final Why why, final boolean written, final int status) {
        final CallFailedException failure = failed(call);
        assertThat(failure.why()).as("%s", failure.toString()).isEqualTo(why);
        assertThat(failure.written()).as("written").isEqualTo(written);
        assertThat(failure.status()).as("status").isEqualTo(status);
    }

    /** Runs a call on another thread. */
    static CompletableFuture<Void> later(final ThrowingCallable call) {
        final CompletableFuture<Void> result = new CompletableFuture<>();
        Thread.ofPlatform()
                .daemon()
                .start(
                        () -> {
                            try {
                                call.call();
                                result.complete(null);
                            } catch (final Throwable ex) {
                                result.completeExceptionally(ex);
                            }
                        });
        return result;
    }

    /** Gives back what a call on another thread threw, as if it were thrown here. */
    static ThrowingCallable outcome(final CompletableFuture<Void> later) {
        return () -> {
            try {
                later.get(10, TimeUnit.SECONDS);
            } catch (final java.util.concurrent.ExecutionException ex) {
                throw ex.getCause();
            }
        };
    }
}
