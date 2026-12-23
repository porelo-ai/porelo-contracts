package org.fuin.porelo.contracts.adapter.agent;

import java.util.List;
import org.fuin.porelo.contracts.base.Contract;
import org.fuin.porelo.contracts.base.Function;

/** The contract Agent 8.1. */
public final class AgentContract {

    /** Name, version and functions. */
    public static final Contract CONTRACT =
            new Contract(
                    "agent",
                    "Agent",
                    8,
                    1,
                    List.of(
                            new Function("definition", true, 0, List.of("Definition")),
                            new Function("build-command", true, 0, List.of("BuildCommand")),
                            new Function(
                                    "extract-credential", false, 0, List.of("ExtractCredential")),
                            new Function("find", false, 0, List.of("Find")),
                            new Function("container-setup", false, 0, List.of("ContainerSetup")),
                            new Function("format-log", false, 0, List.of("Format", "FormatLog")),
                            new Function("ended", false, 0, List.of("Ended")),
                            new Function("tool-events", false, 0, List.of("ToolEvents")),
                            new Function("image-layer", false, 0, List.of("ImageLayer")),
                            new Function("headless", false, 0, List.of("Headless")),
                            new Function("read-usage", false, 0, List.of("ReadUsage"))));

    private AgentContract() {
        throw new UnsupportedOperationException("Utility class");
    }
}
