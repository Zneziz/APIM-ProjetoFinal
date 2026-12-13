package br.edu.ifsp.lms.execucao.application.gateway;

import br.edu.ifsp.lms.execucao.domain.model.TentativaSimulado;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TentativaSimuladoGateway {

    TentativaSimulado salvar(TentativaSimulado tentativa);

    Optional<TentativaSimulado> buscarPorId(UUID tentativaId);

    boolean existeTentativaEmAndamento(UUID simuladoId, UUID alunoId);

    boolean existeQualquerTentativaEmAndamento(UUID simuladoId);

    List<TentativaSimulado> buscarTentativasIniciadasComPrazoVencido(Instant agora);
}
