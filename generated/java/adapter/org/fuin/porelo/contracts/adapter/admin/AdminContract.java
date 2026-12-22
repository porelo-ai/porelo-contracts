package org.fuin.porelo.contracts.adapter.admin;

import java.util.List;
import org.fuin.porelo.contracts.base.Contract;
import org.fuin.porelo.contracts.base.Function;

/** The contract Admin 2.0. */
public final class AdminContract {

    /** Name, version and functions. */
    public static final Contract CONTRACT =
            new Contract(
                    "admin",
                    "Admin",
                    2,
                    0,
                    List.of(
                            new Function(
                                    "deploy-keys",
                                    false,
                                    0,
                                    List.of("AddDeployKey", "DeployKeys", "RemoveDeployKey")),
                            new Function(
                                    "repository-create", false, 0, List.of("CreateRepository"))));

    private AdminContract() {
        throw new UnsupportedOperationException("Utility class");
    }
}
