package br.edu.ifsp.lms.execucao.infrastructure.api;

import br.edu.ifsp.lms.execucao.api.DisponibilizarSimuladoCommand;
import br.edu.ifsp.lms.execucao.api.ExecucaoAvaliacaoPort;
import br.edu.ifsp.lms.execucao.api.SimuladoDisponibilizadoDto;
import br.edu.ifsp.lms.execucao.api.TentativaParaCorrecaoDto;
import br.edu.ifsp.lms.execucao.application.gateway.TentativaSimuladoGateway;
import br.edu.ifsp.lms.execucao.application.usecase.DisponibilizarSimuladoUseCase;
import br.edu.ifsp.lms.execucao.application.usecase.ObterTentativaParaCorrecaoUseCase;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Implementação local da porta ExecucaoAvaliacaoPort dentro do Monólito Modular (Fase 4).
 * Na Fase 5, será substituída por um adaptador HTTP usando Spring RestClient.
 */
@Component
public class ExecucaoAvaliacaoLocalFacade implements ExecucaoAvaliacaoPort {

    private final DisponibilizarSimuladoUseCase disponibilizarSimuladoUseCase;
    private final ObterTentativaParaCorrecaoUseCase obterTentativaParaCorrecaoUseCase;
    private final TentativaSimuladoGateway tentativaGateway;

    public ExecucaoAvaliacaoLocalFacade(
            DisponibilizarSimuladoUseCase disponibilizarSimuladoUseCase,
            ObterTentativaParaCorrecaoUseCase obterTentativaParaCorrecaoUseCase,
            TentativaSimuladoGateway tentativaGateway
    ) {
        this.disponibilizarSimuladoUseCase = disponibilizarSimuladoUseCase;
        this.obterTentativaParaCorrecaoUseCase = obterTentativaParaCorrecaoUseCase;
        this.tentativaGateway = tentativaGateway;
    }

    @Override
    public SimuladoDisponibilizadoDto disponibilizarSimulado(DisponibilizarSimuladoCommand command) {
        return disponibilizarSimuladoUseCase.executar(command);
    }

    @Override
    public TentativaParaCorrecaoDto obterTentativaParaCorrecao(UUID tentativaId) {
        return obterTentativaParaCorrecaoUseCase.executar(tentativaId);
    }

    @Override
    public boolean possuiTentativasEmAndamento(UUID simuladoId) {
        return tentativaGateway.existeQualquerTentativaEmAndamento(simuladoId);
    }
}
