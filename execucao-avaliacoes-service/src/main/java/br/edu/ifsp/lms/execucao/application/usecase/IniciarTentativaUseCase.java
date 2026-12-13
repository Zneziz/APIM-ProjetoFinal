package br.edu.ifsp.lms.execucao.application.usecase;

import br.edu.ifsp.lms.execucao.application.gateway.RelogioGateway;
import br.edu.ifsp.lms.execucao.application.gateway.SimuladoConfiguradoGateway;
import br.edu.ifsp.lms.execucao.application.gateway.TentativaSimuladoGateway;
import br.edu.ifsp.lms.execucao.domain.exception.SimuladoNaoEncontradoException;
import br.edu.ifsp.lms.execucao.domain.exception.TentativaJaEmAndamentoException;
import br.edu.ifsp.lms.execucao.domain.model.SimuladoConfigurado;
import br.edu.ifsp.lms.execucao.domain.model.TentativaSimulado;

import java.util.Objects;
import java.util.UUID;

public class IniciarTentativaUseCase {

    private final SimuladoConfiguradoGateway simuladoGateway;
    private final TentativaSimuladoGateway tentativaGateway;
    private final RelogioGateway relogioGateway;

    public IniciarTentativaUseCase(
            SimuladoConfiguradoGateway simuladoGateway,
            TentativaSimuladoGateway tentativaGateway,
            RelogioGateway relogioGateway
    ) {
        this.simuladoGateway = Objects.requireNonNull(simuladoGateway);
        this.tentativaGateway = Objects.requireNonNull(tentativaGateway);
        this.relogioGateway = Objects.requireNonNull(relogioGateway);
    }

    public TentativaSimulado executar(UUID simuladoId, UUID alunoId) {
        SimuladoConfigurado simulado = simuladoGateway.buscarPorId(simuladoId)
                .orElseThrow(() -> new SimuladoNaoEncontradoException(simuladoId));

        if (tentativaGateway.existeTentativaEmAndamento(simuladoId, alunoId)) {
            throw new TentativaJaEmAndamentoException();
        }

        TentativaSimulado tentativa = TentativaSimulado.iniciar(simulado, alunoId, relogioGateway.agora());
        return tentativaGateway.salvar(tentativa);
    }
}
