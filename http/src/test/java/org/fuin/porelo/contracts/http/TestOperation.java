package org.fuin.porelo.contracts.http;

import java.util.List;
import java.util.Set;
import org.fuin.porelo.contracts.base.Contract;
import org.fuin.porelo.contracts.base.Function;

/** The calls of the tests' contract. */
enum TestOperation implements ContractOperation {
    ECHO("Echo", false, false),
    TAIL("Tail", true, false),
    WATCH("Watch", true, true);

    static final Contract CONTRACT =
            new Contract(
                    "test",
                    "Test",
                    1,
                    0,
                    List.of(new Function("Test", true, 0, List.of("Echo", "Tail", "Watch"))));

    private final String call;

    private final boolean streams;

    private final boolean streamsOnly;

    TestOperation(final String call, final boolean streams, final boolean streamsOnly) {
        this.call = call;
        this.streams = streams;
        this.streamsOnly = streamsOnly;
    }

    /** Routes that run one handler for every call. */
    static OperationRoutes<TestOperation> routes(
            final Allowed allowed, final Guard<TestOperation> guard, final Handler handler) {
        return OperationRoutes.of(
                CONTRACT,
                TestOperation.class,
                operation -> allowed,
                guard,
                operation -> OperationRoutes.Binding.of(Text::read, handler));
    }

    static OperationRoutes<TestOperation> routes(final Handler handler) {
        return routes(Allowed.OWNER, Guard.none(), handler);
    }

    @Override
    public String contract() {
        return "Test";
    }

    @Override
    public String call() {
        return call;
    }

    @Override
    public String function() {
        return "Test";
    }

    @Override
    public boolean streams() {
        return streams;
    }

    @Override
    public boolean streamsOnly() {
        return streamsOnly;
    }

    @Override
    public Set<String> members() {
        return Set.of("text", "secret");
    }
}
