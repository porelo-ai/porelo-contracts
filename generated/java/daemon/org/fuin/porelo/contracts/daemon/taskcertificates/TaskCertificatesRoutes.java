package org.fuin.porelo.contracts.daemon.taskcertificates;

import org.fuin.porelo.contracts.http.Allowed;
import org.fuin.porelo.contracts.http.Guard;
import org.fuin.porelo.contracts.http.OperationRoutes;

/** The routes of TaskCertificates. */
public final class TaskCertificatesRoutes {

    private TaskCertificatesRoutes() {
        throw new UnsupportedOperationException("Utility class");
    }

    /**
     * Makes the routes.
     *
     * @param server What serves the calls.
     * @param allowed Whom each call answers.
     * @param guard What stands around every call.
     * @return The routes, with no cut.
     */
    public static OperationRoutes<Operation> of(
            final TaskCertificatesServer server,
            final java.util.function.Function<Operation, Allowed> allowed,
            final Guard<Operation> guard) {
        return OperationRoutes.of(
                TaskCertificatesContract.CONTRACT,
                Operation.class,
                allowed,
                guard,
                operation ->
                        switch (operation) {
                            case CERTIFY ->
                                    OperationRoutes.Binding.of(
                                            CertifyRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.certify(
                                                                    call.as(
                                                                            CertifyRequest
                                                                                    .class))));
                            case CERTIFY_STOCK ->
                                    OperationRoutes.Binding.of(
                                            CertifyStockRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.certifyStock(
                                                                    call.as(
                                                                            CertifyStockRequest
                                                                                    .class))));
                            case END_STOCK ->
                                    OperationRoutes.Binding.of(
                                            EndStockRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.endStock(
                                                                    call.as(
                                                                            EndStockRequest
                                                                                    .class))));
                            case KEY_STOCK ->
                                    OperationRoutes.Binding.of(
                                            KeyStockRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.keyStock(
                                                                    call.as(
                                                                            KeyStockRequest
                                                                                    .class))));
                            case SIGN_FOR ->
                                    OperationRoutes.Binding.of(
                                            SignForRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.signFor(
                                                                    call.as(
                                                                            SignForRequest
                                                                                    .class))));
                            case STOCK_LEFT ->
                                    OperationRoutes.Binding.of(
                                            StockLeftRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.stockLeft(
                                                                    call.as(
                                                                            StockLeftRequest
                                                                                    .class))));
                            case TOOLS_GRANTED ->
                                    OperationRoutes.Binding.of(
                                            ToolsGrantedRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.toolsGranted(
                                                                    call.as(
                                                                            ToolsGrantedRequest
                                                                                    .class))));
                            case VERIFY_SIGNATURE ->
                                    OperationRoutes.Binding.of(
                                            VerifySignatureRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.verifySignature(
                                                                    call.as(
                                                                            VerifySignatureRequest
                                                                                    .class))));
                        });
    }
}
