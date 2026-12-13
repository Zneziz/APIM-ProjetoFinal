package br.edu.ifsp.lms.execucao.infrastructure.web.dto;

import java.util.List;
import java.util.UUID;

public record ExpirarTentativasResponse(
        int totalExpiradas,
        List<UUID> tentativasExpiradasIds
) {
}
