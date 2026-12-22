package org.fuin.porelo.contracts.http;

import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;
import org.fuin.porelo.contracts.base.Contract;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The routes of a contract by its generated operations. Unmodifiable: each change gives new routes.
 *
 * @param <O> The contract's operations.
 */
public final class OperationRoutes<O extends Enum<O> & ContractOperation>
        implements ContractRoutes {

    private final Contract contract;

    private final Map<O, Route> routes;

    private final @Nullable Supplier<Set<O>> cut;

    private OperationRoutes(
            final Contract contract,
            final Map<O, Route> routes,
            final @Nullable Supplier<Set<O>> cut) {
        this.contract = contract;
        this.routes = routes;
        this.cut = cut;
    }

    /**
     * What the generator gives for one call.
     *
     * @param reader Reads its request.
     * @param handler Runs it on the contract's server.
     */
    public record Binding(RecordReader<? extends WireRecord> reader, Handler handler) {

        /**
         * Binds a call.
         *
         * @param <R> Its request.
         * @param reader Reads its request.
         * @param handler Runs it.
         * @return The binding.
         */
        public static <R extends WireRecord> Binding of(
                final RecordReader<R> reader, final Handler handler) {
            return new Binding(reader, handler);
        }
    }

    /**
     * Makes the routes of a contract; called by generated code.
     *
     * @param <O> The contract's operations.
     * @param contract The contract.
     * @param operations The class of its operations.
     * @param allowed Whom each call answers.
     * @param guard What stands around every call.
     * @param bindings What reads and runs each call.
     * @return The routes, with no cut.
     */
    public static <O extends Enum<O> & ContractOperation> OperationRoutes<O> of(
            final Contract contract,
            final Class<O> operations,
            final Function<O, Allowed> allowed,
            final Guard<O> guard,
            final Function<O, Binding> bindings) {
        final Map<O, Route> routes = new EnumMap<>(operations);
        for (final O operation : EnumSet.allOf(operations)) {
            final Binding binding = bindings.apply(operation);
            final Handler own = own(operation, binding.handler());
            routes.put(
                    operation,
                    new Route(
                            operation,
                            Objects.requireNonNull(allowed.apply(operation), "allowed"),
                            false,
                            binding.reader(),
                            (call, answers) -> guard.around(operation, call, answers, own)));
        }
        return new OperationRoutes<>(contract, routes, null);
    }

    /**
     * Has what the guard lets through answered only as the contract says: a call that only streams
     * to a caller that asked for a stream, and none whose body is no JSON object. Behind the guard,
     * so that a caller it refuses learns neither.
     */
    private static Handler own(final ContractOperation operation, final Handler handler) {
        return (call, answers) -> {
            if (operation.streamsOnly() && !answers.streaming()) {
                throw new ContractException(
                        "StreamRequired",
                        ErrorKind.INVALID.status(),
                        Map.of("method", operation.call()));
            }
            if (call instanceof final ReceivedCall<?> received) {
                received.requireObject();
            }
            handler.handle(call, answers);
        };
    }

    /**
     * Marks calls whose thread is interrupted when their caller goes.
     *
     * @param operations The calls.
     * @return The routes with the mark.
     */
    @SafeVarargs
    public final OperationRoutes<O> endingWithItsCaller(final O... operations) {
        final Map<O, Route> marked = new EnumMap<>(routes);
        for (final O operation : operations) {
            marked.computeIfPresent(
                    operation,
                    (key, route) ->
                            new Route(
                                    route.operation(),
                                    route.allowed(),
                                    true,
                                    route.reader(),
                                    route.handler()));
        }
        return new OperationRoutes<>(contract, marked, cut);
    }

    /**
     * Cuts the routes to a set read anew at each call's admission; a running call keeps what it was
     * admitted with.
     *
     * @param offered Gives the calls offered now.
     * @return The cut routes.
     */
    public OperationRoutes<O> only(final Supplier<Set<O>> offered) {
        return new OperationRoutes<>(contract, routes, offered);
    }

    @Override
    public Contract contract() {
        return contract;
    }

    @Override
    public Collection<Route> routes() {
        return List.copyOf(new ArrayList<>(routes.values()));
    }

    @Override
    public Optional<Route> route(final String call) {
        final Supplier<Set<O>> offered = cut;
        for (final Map.Entry<O, Route> entry : routes.entrySet()) {
            if (entry.getKey().call().equals(call)) {
                return offered == null || offered.get().contains(entry.getKey())
                        ? Optional.of(entry.getValue())
                        : Optional.empty();
            }
        }
        return Optional.empty();
    }

    @Override
    public OperationRoutes<O> wrapped(final BiFunction<Route, Handler, Handler> around) {
        final Map<O, Route> wrapped = new EnumMap<>(routes);
        wrapped.replaceAll(
                (operation, route) ->
                        new Route(
                                route.operation(),
                                route.allowed(),
                                route.endsWithItsCaller(),
                                route.reader(),
                                around.apply(route, route.handler())));
        return new OperationRoutes<>(contract, wrapped, cut);
    }
}
