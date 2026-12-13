package br.edu.ifsp.lms.execucao.application.usecase;

import br.edu.ifsp.lms.execucao.application.gateway.RelogioGateway;
import br.edu.ifsp.lms.execucao.application.gateway.SimuladoConfiguradoGateway;
import br.edu.ifsp.lms.execucao.application.gateway.TentativaSimuladoGateway;
import br.edu.ifsp.lms.execucao.domain.exception.PrazoExpiradoException;
import br.edu.ifsp.lms.execucao.domain.exception.SimuladoNaoEncontradoException;
import br.edu.ifsp.lms.execucao.domain.exception.TentativaNaoEncontradaException;
import br.edu.ifsp.lms.execucao.domain.model.SimuladoConfigurado;
import br.edu.ifsp.lms.execucao.domain.model.TentativaSimulado;

import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public class SalvarRespostasUseCase {

    private final SimuladoConfiguradoGateway simuladoGateway;
    private final TentativaSimuladoGateway tentativaGateway;
    private final RelogioGateway relogioGateway;

    public SalvarRespostasUseCase(
            SimuladoConfiguradoGateway simuladoGateway,
            TentativaSimuladoGateway tentativaGateway,
            RelogioGateway relogioGateway
    ) {
        this.simuladoGateway = Objects.requireNonNull(simuladoGateway);
        this.tentativaGateway = Objects.requireNonNull(tentativaGateway);
        this.relogioGateway = Objects.requireNonNull(relogioGateway);
    }

    public TentativaSimulado executar(UUID tentativaId, Map<UUID, UUID> respostas) {
        TentativaSimulado tentativa = tentativaGateway.buscarPorId(tentativaId)
                .orElseThrow(() -> new TentativaNaoEncontradaException(tentativaId));

        SimuladoConfigurado simulado = simuladoGateway.buscarPorId(tentativa.getSimuladoId())
                .orElseThrow(() -> new SimuladoNaoEncontradoException(tentativa.getSimuladoId()));

        try {
            tentativa.registrarRespostas(simulado, respostas, relogioGateway.agora());
        } catch (PrazoExpiradoException ex) {
            tentativaGateway.salvar(tentativa);
            throw ex;
        }

        return tentativaGateway.salvar(tentativa);
    }
}
