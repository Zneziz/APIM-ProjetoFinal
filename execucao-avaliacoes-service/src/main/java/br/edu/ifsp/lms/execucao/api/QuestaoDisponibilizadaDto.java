package br.edu.ifsp.lms.execucao.api;

import java.util.List;
import java.util.UUID;

public record QuestaoDisponibilizadaDto(
        UUID questaoId,
        String enunciado,
        List<AlternativaDisponibilizadaDto> alternativas
) {
}
