package org.fuin.porelo.contracts.daemon.gate;

import java.io.Serial;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.daemon.common.Need;
import org.fuin.porelo.contracts.http.ContractException;
import org.fuin.porelo.contracts.http.ErrorKind;
import org.jspecify.annotations.Nullable;

/**
 * Central refused authentication; forge and status carry checked HTTP evidence when available.
 * Every selected receive endpoint is checked before any push, including public repositories.
 * storeCommand is empty: this refusal never asks for a replacement token. No Git prompt text.
 */
public final class CentralTokenRefused extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<CentralTokenRefused> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Need need = members_.required("need", Need.SHAPE);
                        final String credential = members_.optional("credential", Shapes.TEXT);
                        final List<String> storeCommand =
                                members_.required("storeCommand", Shapes.list(Shapes.TEXT));
                        final String repository = members_.required("repository", Shapes.TEXT);
                        final List<String> pushed =
                                members_.required("pushed", Shapes.list(Shapes.TEXT));
                        final List<String> upToDate =
                                members_.required("upToDate", Shapes.list(Shapes.TEXT));
                        final String forge = members_.optional("forge", Shapes.TEXT);
                        final Long status_ = members_.optional("status", Shapes.WHOLE);
                        if (!members_.sound()
                                || need == null
                                || storeCommand == null
                                || repository == null
                                || pushed == null
                                || upToDate == null) {
                            return null;
                        }
                        return new CentralTokenRefused(
                                need,
                                credential,
                                storeCommand,
                                repository,
                                pushed,
                                upToDate,
                                forge,
                                status_);
                    });
    private final transient Need need;
    private final transient @Nullable String credential;
    private final transient List<String> storeCommand;
    private final transient String repository;
    private final transient List<String> pushed;
    private final transient List<String> upToDate;
    private final transient @Nullable String forge;
    private final transient @Nullable Long status_;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param need What something needs a credential for. Exactly one of instance and address is
     *     given.
     * @param credential The member credential.
     * @param storeCommand The member storeCommand.
     * @param repository The member repository.
     * @param pushed The member pushed.
     * @param upToDate The member upToDate.
     * @param forge The member forge.
     * @param status_ The member status.
     */
    public CentralTokenRefused(
            final Need need,
            final @Nullable String credential,
            final List<String> storeCommand,
            final String repository,
            final List<String> pushed,
            final List<String> upToDate,
            final @Nullable String forge,
            final @Nullable Long status_) {
        super(
                "CentralTokenRefused",
                ErrorKind.REFUSED.status(),
                parameters_(
                        need,
                        credential,
                        storeCommand,
                        repository,
                        pushed,
                        upToDate,
                        forge,
                        status_));
        this.need = need;
        this.credential = credential;
        this.storeCommand = storeCommand;
        this.repository = repository;
        this.pushed = pushed;
        this.upToDate = upToDate;
        this.forge = forge;
        this.status_ = status_;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final CentralTokenRefused typed = Shapes.read(SHAPE, answered.parameters()).value();
        if (typed == null) {
            return answered;
        }
        typed.initCause(answered);
        return typed;
    }

    /**
     * Gives need.
     *
     * @return What something needs a credential for. Exactly one of instance and address is given.
     */
    public Need need() {
        return need;
    }

    /**
     * Gives credential.
     *
     * @return The member credential.
     */
    public @Nullable String credential() {
        return credential;
    }

    /**
     * Gives storeCommand.
     *
     * @return The member storeCommand.
     */
    public List<String> storeCommand() {
        return storeCommand;
    }

    /**
     * Gives repository.
     *
     * @return The member repository.
     */
    public String repository() {
        return repository;
    }

    /**
     * Gives pushed.
     *
     * @return The member pushed.
     */
    public List<String> pushed() {
        return pushed;
    }

    /**
     * Gives upToDate.
     *
     * @return The member upToDate.
     */
    public List<String> upToDate() {
        return upToDate;
    }

    /**
     * Gives forge.
     *
     * @return The member forge.
     */
    public @Nullable String forge() {
        return forge;
    }

    /**
     * Gives status_.
     *
     * @return The member status.
     */
    public @Nullable Long status_() {
        return status_;
    }

    private static Map<String, @Nullable Object> parameters_(
            final Need need,
            final @Nullable String credential,
            final List<String> storeCommand,
            final String repository,
            final List<String> pushed,
            final List<String> upToDate,
            final @Nullable String forge,
            final @Nullable Long status_) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("need", need.toDocument());
        if (credential != null) {
            document_.put("credential", credential);
        }
        document_.put("storeCommand", storeCommand);
        document_.put("repository", repository);
        document_.put("pushed", pushed);
        document_.put("upToDate", upToDate);
        if (forge != null) {
            document_.put("forge", forge);
        }
        if (status_ != null) {
            document_.put("status", status_);
        }
        return document_;
    }
}
