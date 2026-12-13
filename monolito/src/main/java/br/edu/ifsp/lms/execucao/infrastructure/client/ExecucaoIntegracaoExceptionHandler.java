package br.edu.ifsp.lms.execucao.infrastructure.client;

import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;

@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class ExecucaoIntegracaoExceptionHandler {

    public record IntegracaoErrorResponse(
            int status,
            String erro,
            String mensagem,
            String servicoRemoto,
            Instant timestamp
    ) {
    }

    @ExceptionHandler(ExecucaoIntegracaoException.class)
    public ResponseEntity<IntegracaoErrorResponse> handleExecucaoIntegracao(ExecucaoIntegracaoException ex) {
        return ResponseEntity.status(ex.getStatus()).body(new IntegracaoErrorResponse(
                ex.getStatus().value(),
                ex.getCodigoErro(),
                ex.getMessage(),
                "execucao-avaliacoes-service",
                Instant.now()
        ));
    }
}
