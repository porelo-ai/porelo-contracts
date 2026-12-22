package org.fuin.porelo.contracts.http;

import java.util.Collection;
import java.util.Optional;
import java.util.function.BiFunction;
import org.fuin.porelo.contracts.base.Contract;
import org.fuin.porelo.contracts.base.WireRecord;

/**
 * The routes of one contract, as a server takes them; generated {@code <Contract>Routes} make them.
 */
public interface ContractRoutes {

    /**
     * Gives the contract the routes belong to.
     *
     * @return The contract.
     */
    Contract contract();

    /**
     * Gives every call the contract has, cut or not.
     *
     * @return The routes.
     */
    Collection<Route> routes();

    /**
     * Finds a call at its admission, after the cut of this moment.
     *
     * @param call The call's name.
     * @return The route, empty for a call the contract lacks or the cut leaves out.
     */
    Optional<Route> route(String call);

    /**
     * Gives these routes with each handler wrapped, as a server that answers for a function left
     * out of a describe needs it.
     *
     * @param around Gives the handler that stands in the place of a route's own.
     * @return The routes.
     */
    ContractRoutes wrapped(BiFunction<Route, Handler, Handler> around);

    /**
     * One call's route.
     *
     * @param operation Which call.
     * @param allowed Whom it answers.
     * @param endsWithItsCaller Whether its thread is interrupted when its caller goes.
     * @param reader Reads its request.
     * @param handler Runs it, the guard around it.
     */
    record Route(
            ContractOperation operation,
            Allowed allowed,
            boolean endsWithItsCaller,
            RecordReader<? extends WireRecord> reader,
            Handler handler) {}
}
