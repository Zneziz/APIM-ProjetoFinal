package br.edu.ifsp.lms.execucao.infrastructure.web.dto;

import br.edu.ifsp.lms.execucao.domain.model.TentativaSimulado;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record TentativaResponse(
        UUID tentativaId,
        UUID simuladoId,
        UUID alunoId,
        String status,
        Instant iniciadaEm,
        Instant prazoLimite,
        Instant submetidaEm,
        boolean confirmadaComQuestoesEmBranco,
        List<RespostaItemResponse> respostas
) {
    public record RespostaItemResponse(UUID questaoId, UUID alternativaId, Instant respondidaEm) {
    }

    public static TentativaResponse fromDomain(TentativaSimulado tentativa) {
        List<RespostaItemResponse> itens = tentativa.getRespostas().values().stream()
                .map(r -> new RespostaItemResponse(r.getQuestaoId(), r.getAlternativaId(), r.getRespondidaEm()))
                .toList();
        return new TentativaResponse(
                tentativa.getId(),
                tentativa.getSimuladoId(),
                tentativa.getAlunoId(),
                tentativa.getStatus().name(),
                tentativa.getIniciadaEm(),
                tentativa.getPrazoLimite(),
                tentativa.getSubmetidaEm(),
                tentativa.isConfirmadaComQuestoesEmBranco(),
                itens
        );
    }
}
