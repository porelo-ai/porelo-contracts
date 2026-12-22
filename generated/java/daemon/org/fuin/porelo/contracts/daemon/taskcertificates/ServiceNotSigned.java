package org.fuin.porelo.contracts.daemon.taskcertificates;

import java.io.Serial;
import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.http.ContractException;
import org.fuin.porelo.contracts.http.ErrorKind;
import org.jspecify.annotations.Nullable;

/**
 * The service named is not one the project file's signed list names, so no task of the project
 * signs for it and no signature for it is judged. 'service' is the name as the call gave it.
 */
public final class ServiceNotSigned extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<ServiceNotSigned> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String service = members_.required("service", Shapes.TEXT);
                        if (!members_.sound() || service == null) {
                            return null;
                        }
                        return new ServiceNotSigned(service);
                    });
    private final transient String service;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param service The member service.
     */
    public ServiceNotSigned(final String service) {
        super("ServiceNotSigned", ErrorKind.REFUSED.status(), parameters_(service));
        this.service = service;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final ServiceNotSigned typed = Shapes.read(SHAPE, answered.parameters()).value();
        if (typed == null) {
            return answered;
        }
        typed.initCause(answered);
        return typed;
    }

    /**
     * Gives service.
     *
     * @return The member service.
     */
    public String service() {
        return service;
    }

    private static Map<String, @Nullable Object> parameters_(final String service) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("service", service);
        return document_;
    }
}
