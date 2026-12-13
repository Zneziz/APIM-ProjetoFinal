package br.edu.ifsp.lms.execucao.api;

import java.time.Instant;
import java.util.UUID;

public record SimuladoDisponibilizadoDto(
        UUID simuladoId,
        UUID disciplinaId,
        String titulo,
        Instant janelaInicio,
        Instant janelaFim,
        int totalQuestoes
) {
}
