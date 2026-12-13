package br.edu.ifsp.lms.execucao.domain.exception;

import java.util.UUID;

public class SimuladoNaoEncontradoException extends ExecucaoDomainException {

    public SimuladoNaoEncontradoException(UUID simuladoId) {
        super("Simulado não encontrado para execução: " + simuladoId);
    }
}
