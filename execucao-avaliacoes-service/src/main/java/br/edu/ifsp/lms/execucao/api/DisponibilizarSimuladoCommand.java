package br.edu.ifsp.lms.execucao.api;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record DisponibilizarSimuladoCommand(
        UUID simuladoId,
        UUID disciplinaId,
        String titulo,
        Instant janelaInicio,
        Instant janelaFim,
        List<QuestaoDisponibilizadaDto> questoes
) {
}
