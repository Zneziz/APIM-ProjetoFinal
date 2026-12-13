package br.edu.ifsp.lms.execucao.application.gateway;

import br.edu.ifsp.lms.execucao.domain.model.SimuladoConfigurado;

import java.util.Optional;
import java.util.UUID;

public interface SimuladoConfiguradoGateway {

    SimuladoConfigurado salvar(SimuladoConfigurado simulado);

    Optional<SimuladoConfigurado> buscarPorId(UUID simuladoId);
}
