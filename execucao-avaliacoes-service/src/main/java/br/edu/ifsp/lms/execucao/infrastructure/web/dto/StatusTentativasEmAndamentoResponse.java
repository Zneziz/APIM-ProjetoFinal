package br.edu.ifsp.lms.execucao.infrastructure.web.dto;

import java.util.UUID;

public record StatusTentativasEmAndamentoResponse(
        UUID simuladoId,
        boolean possuiTentativasEmAndamento
) {
}
