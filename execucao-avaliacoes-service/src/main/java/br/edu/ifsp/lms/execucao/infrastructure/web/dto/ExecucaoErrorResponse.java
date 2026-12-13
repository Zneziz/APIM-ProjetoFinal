package br.edu.ifsp.lms.execucao.infrastructure.web.dto;

import java.time.Instant;

public record ExecucaoErrorResponse(
        int status,
        String erro,
        String mensagem,
        Integer questoesEmBranco,
        Instant timestamp
) {
}
