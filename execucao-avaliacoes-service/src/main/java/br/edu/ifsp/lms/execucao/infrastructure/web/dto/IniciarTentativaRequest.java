package br.edu.ifsp.lms.execucao.infrastructure.web.dto;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record IniciarTentativaRequest(
        @NotNull(message = "alunoId é obrigatório")
        UUID alunoId
) {
}
