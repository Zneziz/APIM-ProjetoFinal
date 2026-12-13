package br.edu.ifsp.lms.execucao.infrastructure.web;

import br.edu.ifsp.lms.execucao.domain.exception.*;
import br.edu.ifsp.lms.execucao.infrastructure.web.dto.*;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;

@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class ExecucaoExceptionHandler {

    @ExceptionHandler(ExecucaoDomainException.class)
    public ResponseEntity<ExecucaoErrorResponse> handleExecucaoDomainException(ExecucaoDomainException ex) {
        HttpStatus status = HttpStatus.UNPROCESSABLE_ENTITY;
        String codigo = "REGRA_EXECUCAO";
        Integer questoesEmBranco = null;

        if (ex instanceof SimuladoNaoEncontradoException || ex instanceof TentativaNaoEncontradaException) {
            status = HttpStatus.NOT_FOUND;
            codigo = "NAO_ENCONTRADO";
        } else if (ex instanceof TentativaJaEmAndamentoException
                || ex instanceof TentativaJaFinalizadaException
                || ex instanceof TentativaNaoFinalizadaException) {
            status = HttpStatus.CONFLICT;
            codigo = "CONFLITO_ESTADO";
        } else if (ex instanceof QuestoesEmBrancoNaoConfirmadasException q) {
            codigo = "QUESTOES_EM_BRANCO";
            questoesEmBranco = q.getQuantidadeEmBranco();
        }

        return ResponseEntity.status(status).body(new ExecucaoErrorResponse(
                status.value(),
                codigo,
                ex.getMessage(),
                questoesEmBranco,
                Instant.now()
        ));
    }
}
