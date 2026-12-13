package br.edu.ifsp.lms.execucao.application.usecase;

import br.edu.ifsp.lms.execucao.application.gateway.RelogioGateway;
import br.edu.ifsp.lms.execucao.application.gateway.SimuladoConfiguradoGateway;
import br.edu.ifsp.lms.execucao.application.gateway.TentativaSimuladoGateway;
import br.edu.ifsp.lms.execucao.domain.exception.PrazoExpiradoException;
import br.edu.ifsp.lms.execucao.domain.exception.SimuladoNaoEncontradoException;
import br.edu.ifsp.lms.execucao.domain.exception.TentativaNaoEncontradaException;
import br.edu.ifsp.lms.execucao.domain.model.SimuladoConfigurado;
import br.edu.ifsp.lms.execucao.domain.model.TentativaSimulado;

import java.util.Objects;
import java.util.UUID;

public class SubmeterTentativaUseCase {

    private final SimuladoConfiguradoGateway simuladoGateway;
    private final TentativaSimuladoGateway tentativaGateway;
    private final RelogioGateway relogioGateway;

    public SubmeterTentativaUseCase(
            SimuladoConfiguradoGateway simuladoGateway,
            TentativaSimuladoGateway tentativaGateway,
            RelogioGateway relogioGateway
    ) {
        this.simuladoGateway = Objects.requireNonNull(simuladoGateway);
        this.tentativaGateway = Objects.requireNonNull(tentativaGateway);
        this.relogioGateway = Objects.requireNonNull(relogioGateway);
    }

    public TentativaSimulado executar(UUID tentativaId, boolean confirmarComQuestoesEmBranco) {
        TentativaSimulado tentativa = tentativaGateway.buscarPorId(tentativaId)
                .orElseThrow(() -> new TentativaNaoEncontradaException(tentativaId));

        SimuladoConfigurado simulado = simuladoGateway.buscarPorId(tentativa.getSimuladoId())
                .orElseThrow(() -> new SimuladoNaoEncontradoException(tentativa.getSimuladoId()));

        try {
            tentativa.submeter(simulado, confirmarComQuestoesEmBranco, relogioGateway.agora());
        } catch (PrazoExpiradoException ex) {
            tentativaGateway.salvar(tentativa);
            throw ex;
        }

        return tentativaGateway.salvar(tentativa);
    }
}
