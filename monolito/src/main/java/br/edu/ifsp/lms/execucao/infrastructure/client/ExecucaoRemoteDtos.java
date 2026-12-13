package br.edu.ifsp.lms.execucao.infrastructure.client;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Representação isolada (Camada Anticorrupção) dos payloads JSON trocados via HTTP
 * com o microsserviço execucao-avaliacoes-service.
 */
public final class ExecucaoRemoteDtos {

    private ExecucaoRemoteDtos() {
    }

    public record RemoteAlternativaRequest(
            UUID alternativaId,
            String texto
    ) {
    }

    public record RemoteQuestaoRequest(
            UUID questaoId,
            String enunciado,
            List<RemoteAlternativaRequest> alternativas
    ) {
    }

    public record RemoteDisponibilizarSimuladoRequest(
            UUID simuladoId,
            UUID disciplinaId,
            String titulo,
            Instant janelaInicio,
            Instant janelaFim,
            List<RemoteQuestaoRequest> questoes
    ) {
    }

    public record RemoteSimuladoDisponibilizadoPayload(
            UUID simuladoId,
            UUID disciplinaId,
            String titulo,
            Instant janelaInicio,
            Instant janelaFim,
            int totalQuestoes
    ) {
    }

    public record RemoteRespostaPayload(
            UUID questaoId,
            UUID alternativaId
    ) {
    }

    public record RemoteTentativaParaCorrecaoPayload(
            UUID tentativaId,
            UUID simuladoId,
            UUID alunoId,
            String status,
            Instant iniciadaEm,
            Instant submetidaEm,
            boolean confirmadaComQuestoesEmBranco,
            List<RemoteRespostaPayload> respostas
    ) {
    }

    public record RemoteStatusTentativasPayload(
            UUID simuladoId,
            boolean possuiTentativasEmAndamento
    ) {
    }

    public record RemoteErrorPayload(
            Integer status,
            String erro,
            String mensagem,
            Integer questoesEmBranco,
            Instant timestamp
    ) {
    }
}
