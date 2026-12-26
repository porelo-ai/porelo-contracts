package org.fuin.porelo.contracts.http;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;

/** The trial's native program: serves and calls itself, then leaves a list open and is refused. */
public final class Native {
    private Native() {}

    public static void main(final String[] args) throws Exception {
        final Path folder = Path.of(args[0], "s");
        try (Served served = Served.by(folder, (call, answers) -> answers.last(new Text("pong")))) {
            System.out.println("CLOSED " + ping(served));
            final WindowsCalls windows = new WindowsCalls();
            final String own = windows.ownSid();
            windows.set(served.socket(), "O:" + own + "D:P(A;;FA;;;" + own + ")(A;;FA;;;WD)");
            try {
                System.out.println("OPEN " + ping(served));
                System.exit(1);
            } catch (final Exception ex) {
                System.out.println("OPEN refused: " + ex);
            }
        }
        System.out.println("LEFT " + Files.exists(folder.resolve("d.sock")));
        System.exit(0);
    }

    private static String ping(final Served served) throws Exception {
        try (HttpClient client = served.client()) {
            return client.call(TestOperation.ECHO, new Text("ping"), Text::read, Limits.within(Duration.ofSeconds(10)))
                    .value().text();
        }
    }
}
