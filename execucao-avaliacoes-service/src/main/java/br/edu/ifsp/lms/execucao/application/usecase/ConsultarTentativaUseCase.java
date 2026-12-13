package br.edu.ifsp.lms.execucao.application.usecase;

import br.edu.ifsp.lms.execucao.application.gateway.TentativaSimuladoGateway;
import br.edu.ifsp.lms.execucao.domain.exception.TentativaNaoEncontradaException;
import br.edu.ifsp.lms.execucao.domain.model.TentativaSimulado;

import java.util.Objects;
import java.util.UUID;

public class ConsultarTentativaUseCase {

    private final TentativaSimuladoGateway tentativaGateway;

    public ConsultarTentativaUseCase(TentativaSimuladoGateway tentativaGateway) {
        this.tentativaGateway = Objects.requireNonNull(tentativaGateway);
    }

    public TentativaSimulado executar(UUID tentativaId) {
        return tentativaGateway.buscarPorId(tentativaId)
                .orElseThrow(() -> new TentativaNaoEncontradaException(tentativaId));
    }
}
