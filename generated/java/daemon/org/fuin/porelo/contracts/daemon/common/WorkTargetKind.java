package org.fuin.porelo.contracts.daemon.common;

/**
 * What kind of place approved work goes to. It alone decides what a screen says, never the form of
 * the address; an unknown one is shown by its address.
 *
 * <p>One of `CHECKOUT`, `FORGE`, `SOURCES`.
 *
 * <p>- `CHECKOUT`: The work of a guarded task of 'default' started in a checkout on this machine,
 * one Porelo made at an earlier start included, goes back into that checkout, its subtrees'
 * directories with it. Nothing leaves the machine; the person pushes on. - `FORGE`: The work of an
 * online task, or of a guarded one started without a checkout, goes to the central forge; on a host
 * with its own forge an approval brings it to that forge first, and PushToCentral on to the central
 * one. A start that names a project other than 'default' is one of these, also when it is made in a
 * checkout. - `SOURCES`: The work of a guarded task whose start made its checkout from several
 * addresses goes to each of them, for its directory.
 *
 * <p>The words known today; a reader passes over one it does not know.
 */
public final class WorkTargetKind {
    /** CHECKOUT. */
    public static final String CHECKOUT = "CHECKOUT";

    /** FORGE. */
    public static final String FORGE = "FORGE";

    /** SOURCES. */
    public static final String SOURCES = "SOURCES";

    private WorkTargetKind() {
        throw new UnsupportedOperationException("Utility class");
    }
}
