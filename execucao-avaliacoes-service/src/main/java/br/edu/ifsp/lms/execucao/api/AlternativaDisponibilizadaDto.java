package br.edu.ifsp.lms.execucao.api;

import java.util.UUID;

public record AlternativaDisponibilizadaDto(
        UUID alternativaId,
        String texto
) {
}
