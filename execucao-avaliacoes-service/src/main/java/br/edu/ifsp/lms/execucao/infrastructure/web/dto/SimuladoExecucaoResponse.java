package br.edu.ifsp.lms.execucao.infrastructure.web.dto;

import br.edu.ifsp.lms.execucao.domain.model.SimuladoConfigurado;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record SimuladoExecucaoResponse(
        UUID simuladoId,
        UUID disciplinaId,
        String titulo,
        Instant janelaInicio,
        Instant janelaFim,
        List<QuestaoExecucaoDto> questoes
) {
    public record QuestaoExecucaoDto(
            UUID questaoId,
            String enunciado,
            List<AlternativaExecucaoDto> alternativas
    ) {
    }

    public record AlternativaExecucaoDto(
            UUID alternativaId,
            String texto
    ) {
    }

    public static SimuladoExecucaoResponse fromDomain(SimuladoConfigurado simulado) {
        List<QuestaoExecucaoDto> questoesDto = simulado.getQuestoes().stream()
                .map(q -> new QuestaoExecucaoDto(
                        q.getQuestaoId(),
                        q.getEnunciado(),
                        q.getAlternativas().stream()
                                .map(a -> new AlternativaExecucaoDto(a.getAlternativaId(), a.getTexto()))
                                .toList()
                ))
                .toList();
        return new SimuladoExecucaoResponse(
                simulado.getSimuladoId(),
                simulado.getDisciplinaId(),
                simulado.getTitulo(),
                simulado.getJanelaInicio(),
                simulado.getJanelaFim(),
                questoesDto
        );
    }
}
