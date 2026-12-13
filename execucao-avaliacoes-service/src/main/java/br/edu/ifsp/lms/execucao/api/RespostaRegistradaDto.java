package br.edu.ifsp.lms.execucao.api;

import java.util.UUID;

public record RespostaRegistradaDto(
        UUID questaoId,
        UUID alternativaId
) {
}
