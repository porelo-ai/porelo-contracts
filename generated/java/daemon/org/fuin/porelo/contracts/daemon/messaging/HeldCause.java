package org.fuin.porelo.contracts.daemon.messaging;

/**
 * What holds a message for a person:
 *
 * <p>- `filter`: the filter found something. The standing says what came of it: with
 * refused-by-filter the filter stopped the message on its way out, with held it only reported that
 * it would have, in either direction, or refused it on its way in. It goes before the other two,
 * and stands also when the filter's answer is no longer there. - `every-message`: a message on its
 * way out, to a receiver for whom a person releases every message. - `outside`: a message on its
 * way in, which comes from outside this machine and is not trusted here, where `filter` does not
 * apply.
 *
 * <p>"" for a message that waits for another reason, and for one that waits for nobody. Another
 * reason is for instance a limit reached, a message going out that no key signed, or one coming in
 * whose sender is trusted here while the filter is missing, stopped or could not read it. An open
 * list: with "" or a word a reader does not know, it shows the explanations and offers what the
 * standing allows.
 *
 * <p>The words known today; a reader passes over one it does not know.
 */
public final class HeldCause {
    /** filter. */
    public static final String FILTER = "filter";

    /** every-message. */
    public static final String EVERY_MESSAGE = "every-message";

    /** outside. */
    public static final String OUTSIDE = "outside";

    private HeldCause() {
        throw new UnsupportedOperationException("Utility class");
    }
}
