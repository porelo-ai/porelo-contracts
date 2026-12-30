package org.fuin.porelo.contracts.daemon.taskcertificates;

import org.fuin.porelo.contracts.http.CallFailedException;
import org.fuin.porelo.contracts.http.ContractException;
import org.fuin.porelo.contracts.http.HttpClient;
import org.fuin.porelo.contracts.http.Limits;

/**
 * Calls TaskCertificates.
 *
 * @param http The connection; other contracts' clients may stand on it too.
 */
public record TaskCertificatesClient(HttpClient http) {

    /**
     * Answers a start waiting for its certificate, with the certificate or with the words it ends
     * with, one of them. What comes back is checked as any other, and the start refuses what does
     * not hold. A start waits five minutes, or until its stream closes. An id no start waits by is
     * NoSuchStart.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public CertifyAnswer certify(final CertifyRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.CERTIFY, request, CertifyAnswer::read, limits).value();
        } catch (final ContractException ex) {
            throw TaskCertificatesErrors.typed(ex);
        }
    }

    /**
     * Takes back the certificates for the keys KeyStock wanted, one OpenSSH certificate each. Each
     * is checked as a start checks one: this key, exactly its principal, valid now, ending no later
     * than its key's until and at most task.certificate_days away, signed by a certifier of the
     * project, and carrying a release&#64;porelo extension that reads, for exactly this purpose;
     * one that does not hold - one with no release among them - is refused StockCertificateRefused
     * and none of the call is kept. left counts the certified keys of the whole stock, whatever
     * they are released for, those whose certificate or release does not read among them, while
     * StockLeft lists only the readable ones. VaultLocked while the vault is locked.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public CertifyStockAnswer certifyStock(final CertifyStockRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.CERTIFY_STOCK, request, CertifyStockAnswer::read, limits)
                    .value();
        } catch (final ContractException ex) {
            throw TaskCertificatesErrors.typed(ex);
        }
    }

    /**
     * Drops the keys of the stock not yet drawn. A key a start has drawn belongs to its task and
     * keeps its certificate until its own end, so ending right after a start that drew is safe.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public EndStockAnswer endStock(final EndStockRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.END_STOCK, request, EndStockAnswer::read, limits).value();
        } catch (final ContractException ex) {
            throw TaskCertificatesErrors.typed(ex);
        }
    }

    /**
     * The person's own agent fills a stock of task keys for one project and one purpose. purpose is
     * the caller's opaque text, 1 to 200 characters without control characters (else
     * InvalidParameter, in every stock method); Porelo reads no structure from it and keeps one
     * stock per project and purpose. release is what the keys are wanted for; one that cannot be
     * signed in (a repository name of another shape or named twice, work too long or holding a
     * forbidden character, no repository without wholeProject) is InvalidParameter naming release.
     * Only the unused certified keys whose own release covers this one count, beside the keys not
     * certified yet: a key covers it when its repositories hold each of release's, and wholeProject
     * too when release asks it; work is not compared, and a key certified before releases covers
     * every release. Makes keys on this machine up to count and answers in wanted those that lack a
     * certificate, as many as count still needs; left counts the certified keys left that cover
     * release. A higher count later adds keys, the same count adds none; until (ISO-8601 UTC) holds
     * for the keys made by this call only, and each wanted key names its own. Certifying starts
     * nothing. The private halves lie in the person's vault: VaultLocked while it is locked. Never
     * over a task's endpoint or an MCP client. certifiers are the keys that may certify the
     * project's keys, as a start's CertificateAsk gives them, once for the whole answer; empty
     * where nobody certifies, and for the default project, which its starter's key certifies. Each
     * certificate's key id is its key's key_id.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public KeyStockAnswer keyStock(final KeyStockRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.KEY_STOCK, request, KeyStockAnswer::read, limits).value();
        } catch (final ContractException ex) {
            throw TaskCertificatesErrors.typed(ex);
        }
    }

    /**
     * Signs one request a task's porelo-mcp sends a service its project names in the project file's
     * signed list, so that service knows which task wrote. Served only on a task's own socket, and
     * only while the project file's signed list names a service; any other socket answers
     * MethodNotFound and its description lacks the call. The task is the socket's, never a
     * parameter. service is checked first: one not shaped [a-z][a-z0-9-]*, at most 32 characters,
     * is InvalidParameter naming service, and one the project file's signed list does not name is
     * ServiceNotSigned. bytes is the standard base64 of the request form, at most 4096 bytes
     * decoded, beginning with the label porelo-service-&lt;service&gt;-task-request-1 and a zero
     * byte, else InvalidParameter names bytes; porelod checks the label and the size, never the
     * fields after it. signature is the armored SSHSIG, as ssh-keygen -Y sign writes it, in the
     * namespace porelo-service-&lt;service&gt;, made with the task's key and naming its
     * certificate, read from the vault at each call; principal is
     * task:&lt;project&gt;:&lt;task&gt;. TaskUncertified when the task has no key or certificate,
     * its certificate names another principal, or the vault is locked; CertificateEnded when the
     * certificate is no longer valid. Nothing is kept of the call. What the task may call of the
     * service is not judged here, since the fields of the request form are the service's: the
     * service asks VerifySignature when it receives the call.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public SignForAnswer signFor(final SignForRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.SIGN_FOR, request, SignForAnswer::read, limits).value();
        } catch (final ContractException ex) {
            throw TaskCertificatesErrors.typed(ex);
        }
    }

    /**
     * The certified keys left in the stock, the end of each and what it is released for, read from
     * its certificate; a key past its end is dropped and counts as missing at the next KeyStock,
     * and one whose certificate or release does not read starts nothing and is not listed. Makes
     * none and needs no open vault.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public StockLeftAnswer stockLeft(final StockLeftRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.STOCK_LEFT, request, StockLeftAnswer::read, limits).value();
        } catch (final ContractException ex) {
            throw TaskCertificatesErrors.typed(ex);
        }
    }

    /**
     * Which of a service's operations the task may call now: those its own grant and the project
     * file's release both allow. It is for listing alone, since the service asks VerifySignature at
     * each call and only that answer counts. Served only on a task's own socket, and only while the
     * project file lists a service; any other socket answers MethodNotFound and its description
     * lacks the call. The task is the socket's, never a parameter. A service the file does not list
     * is ServiceNotSigned; one it lists without a release grants nothing, which is an empty list.
     * An operation without a name that is not sampling, or sampling with one, is InvalidParameter
     * naming operations. A file or a record of the task that cannot be read is CheckImpossible
     * (listingUnreadable), never a grant.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public ToolsGrantedAnswer toolsGranted(final ToolsGrantedRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.TOOLS_GRANTED, request, ToolsGrantedAnswer::read, limits)
                    .value();
        } catch (final ContractException ex) {
            throw TaskCertificatesErrors.typed(ex);
        }
    }

    /**
     * Whose task signed a request to a service, for that service to know who wrote it: the
     * signature verifies in the namespace porelo-service-&lt;service&gt;, through a certificate
     * naming exactly one task of the project, issued by a key that certifies the project's tasks
     * today, and valid now. service is one the project file's signed list names; it names the
     * namespace, and a caller never gives one. bytes is the request form, its label
     * porelo-service-&lt;service&gt;-task-request-1 and a zero byte first and at most 4096 bytes;
     * signature is the SSH signature over it, not armored. Both are base64, base64url taken too. A
     * service or project name of another shape, or a text that is no base64, answers
     * InvalidParameter.
     *
     * <p>The signature is judged first, so whoever is no task of the project learns nothing about a
     * grant. Then the operation is judged: the task's recorded grant and the project file's release
     * must both allow it now, else the answer is ToolNotGranted; a listed service without a release
     * grants nothing. A call without a kind is judged as a tool. A call that names no operation is
     * InvalidParameter naming operation, unless its kind is sampling or none. Sampling beside an
     * operation is InvalidParameter naming operation, and none beside an operation or an access is
     * InvalidParameter naming that member. The kind none proves who signed and says nothing about
     * what the task may do: a service gives it only for a request it knows to be no operation, and
     * refuses itself one it cannot name.
     *
     * <p>Where the project's file is on this machine and does not list the service, the answer is
     * ServiceNotSigned, and where a file found cannot be read it is CheckImpossible
     * (listingUnreadable), both for every kind. Where the project's file is not on this machine, or
     * the task's record is not or cannot be read, nothing says what was granted: an operation is
     * CheckImpossible (listingUnreadable) too, its detail naming what is missing, never taken as
     * granted, and the kind none is judged by the signature alone. A grant belongs to the task
     * whose key signed: where this machine holds another key for a task of that name, that task's
     * record is not here, and an operation is CheckImpossible in the same way. A daemon whose
     * TaskCertificates is older than 1.2 judges no operation, so a service that names one takes its
     * answer only from a daemon that Info gives as 1.2 or later. A name that is neither a project
     * of the organization nor one of no organization whose file is on this machine is
     * SignatureRefused (projectNotListed), and so is a project of no organization while nobody
     * certifies its tasks. Where it cannot be said whether the organization names the project, the
     * answer is CheckImpossible (listingUnreadable). Answered on the person's own socket alone.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public VerifySignatureAnswer verifySignature(
            final VerifySignatureRequest request, final Limits limits) throws CallFailedException {
        try {
            return http.call(
                            Operation.VERIFY_SIGNATURE,
                            request,
                            VerifySignatureAnswer::read,
                            limits)
                    .value();
        } catch (final ContractException ex) {
            throw TaskCertificatesErrors.typed(ex);
        }
    }
}
