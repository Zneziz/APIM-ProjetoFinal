package br.edu.ifsp.lms.execucao.api;

import java.util.UUID;

/**
 * Interface pública (Port) exposta pelo Bounded Context Execução de Avaliações.
 * Outros módulos do monólito devem interagir exclusivamente por meio deste contrato.
 * Na Fase 5, a implementação local será substituída por um cliente HTTP (RestClient).
 */
public interface ExecucaoAvaliacaoPort {

    SimuladoDisponibilizadoDto disponibilizarSimulado(DisponibilizarSimuladoCommand command);

    TentativaParaCorrecaoDto obterTentativaParaCorrecao(UUID tentativaId);

    boolean possuiTentativasEmAndamento(UUID simuladoId);
}
