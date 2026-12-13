package br.edu.ifsp.lms.execucao.infrastructure.web.dto;

import jakarta.validation.constraints.NotNull;

import java.util.Map;
import java.util.UUID;

public record SalvarRespostasRequest(
        @NotNull(message = "respostas é obrigatório")
        Map<UUID, UUID> respostas
) {
}
