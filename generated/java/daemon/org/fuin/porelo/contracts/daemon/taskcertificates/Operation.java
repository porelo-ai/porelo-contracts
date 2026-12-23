package org.fuin.porelo.contracts.daemon.taskcertificates;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;
import org.fuin.porelo.contracts.http.ContractOperation;

/** The calls of TaskCertificates. */
public enum Operation implements ContractOperation {
    /**
     * Answers a start waiting for its certificate, with the certificate or with the words it ends
     * with, one of them.
     */
    CERTIFY("Certify", "TaskCertificates", false, false, "start", "certificate", "refused"),
    /** Takes back the certificates for the keys KeyStock wanted, one OpenSSH certificate each. */
    CERTIFY_STOCK(
            "CertifyStock", "TaskCertificates", false, false, "project", "purpose", "certificates"),
    /** Drops the keys of the stock not yet drawn. */
    END_STOCK("EndStock", "TaskCertificates", false, false, "project", "purpose"),
    /** The person's own agent fills a stock of task keys for one project and one purpose. */
    KEY_STOCK(
            "KeyStock",
            "TaskCertificates",
            false,
            false,
            "project",
            "purpose",
            "count",
            "until",
            "release"),
    /**
     * Signs one request a task's porelo-mcp sends a service its project names in the project file's
     * signed list, so that service knows which task wrote.
     */
    SIGN_FOR("SignFor", "TaskCertificates", false, false, "service", "bytes"),
    /**
     * The certified keys left in the stock, the end of each and what it is released for, read from
     * its certificate; a key past its end is dropped and counts as missing at the next KeyStock,
     * and one whose certificate or release does not read starts nothing and is not listed.
     */
    STOCK_LEFT("StockLeft", "TaskCertificates", false, false, "project", "purpose"),
    /**
     * Which of a service's operations the task may call now: those its own grant and the project
     * file's release both allow.
     */
    TOOLS_GRANTED("ToolsGranted", "TaskCertificates", false, false, "service", "operations"),
    /**
     * Whose task signed a request to a service, for that service to know who wrote it: the
     * signature verifies in the namespace porelo-service-&lt;service&gt;, through a certificate
     * naming exactly one task of the project, issued by a person the organization lists for the
     * project today, and valid now.
     */
    VERIFY_SIGNATURE(
            "VerifySignature",
            "TaskCertificates",
            false,
            false,
            "service",
            "project",
            "bytes",
            "signature",
            "operation",
            "kind",
            "access");
    private final String call;

    private final String function;

    private final boolean streams;

    private final boolean streamsOnly;

    private final Set<String> members;

    Operation(
            final String call,
            final String function,
            final boolean streams,
            final boolean streamsOnly,
            final String... members) {
        this.call = call;
        this.function = function;
        this.streams = streams;
        this.streamsOnly = streamsOnly;
        this.members = Collections.unmodifiableSet(new LinkedHashSet<>(Arrays.asList(members)));
    }

    @Override
    public String contract() {
        return "TaskCertificates";
    }

    @Override
    public String call() {
        return call;
    }

    @Override
    public String function() {
        return function;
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
        return members;
    }
}
