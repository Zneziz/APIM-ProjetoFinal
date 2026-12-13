package br.edu.ifsp.lms.execucao.application.usecase;

import br.edu.ifsp.lms.execucao.application.gateway.SimuladoConfiguradoGateway;
import br.edu.ifsp.lms.execucao.domain.exception.SimuladoNaoEncontradoException;
import br.edu.ifsp.lms.execucao.domain.model.SimuladoConfigurado;

import java.util.Objects;
import java.util.UUID;

public class ConsultarSimuladoUseCase {

    private final SimuladoConfiguradoGateway simuladoGateway;

    public ConsultarSimuladoUseCase(SimuladoConfiguradoGateway simuladoGateway) {
        this.simuladoGateway = Objects.requireNonNull(simuladoGateway);
    }

    public SimuladoConfigurado executar(UUID simuladoId) {
        return simuladoGateway.buscarPorId(simuladoId)
                .orElseThrow(() -> new SimuladoNaoEncontradoException(simuladoId));
    }
}
