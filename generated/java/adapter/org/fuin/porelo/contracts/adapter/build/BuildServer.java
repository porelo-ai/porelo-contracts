package org.fuin.porelo.contracts.adapter.build;

import java.io.IOException;
import org.fuin.porelo.contracts.http.Call;

/** What serves Build. */
public interface BuildServer {
    /**
     * What the build of one commit did. runs names each run of the commit at every answer, also
     * while queued or running; absent from a reader from before, which Porelo hears as none. jobs
     * is every job the forge reports for the commit, in its order, once the verdict is "failure" or
     * final - empty while queued or running, and for "unknown" - at most 50. logs says which of
     * them carry their log: "none" downloads no log, "failure" each failed job's, "all" every job's
     * once the verdict is final; absent, "failure".
     *
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    BuildAnswer build(Call<BuildRequest> call) throws IOException;

    /**
     * The commit a branch points at; "" when the forge has no such branch.
     *
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    HeadAnswer head(Call<HeadRequest> call) throws IOException;
}
