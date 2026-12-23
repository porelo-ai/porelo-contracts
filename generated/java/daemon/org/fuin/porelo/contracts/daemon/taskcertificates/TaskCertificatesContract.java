package org.fuin.porelo.contracts.daemon.taskcertificates;

import java.util.List;
import org.fuin.porelo.contracts.base.Contract;
import org.fuin.porelo.contracts.base.Function;

/** The contract TaskCertificates 1.2. */
public final class TaskCertificatesContract {

    /** Name, version and functions. */
    public static final Contract CONTRACT =
            new Contract(
                    "task-certificates",
                    "TaskCertificates",
                    1,
                    2,
                    List.of(
                            new Function(
                                    "TaskCertificates",
                                    true,
                                    0,
                                    List.of(
                                            "Certify",
                                            "CertifyStock",
                                            "EndStock",
                                            "KeyStock",
                                            "SignFor",
                                            "StockLeft",
                                            "ToolsGranted",
                                            "VerifySignature"))));

    private TaskCertificatesContract() {
        throw new UnsupportedOperationException("Utility class");
    }
}
