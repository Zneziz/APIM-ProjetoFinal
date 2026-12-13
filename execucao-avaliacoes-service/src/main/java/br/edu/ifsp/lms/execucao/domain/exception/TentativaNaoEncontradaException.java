package br.edu.ifsp.lms.execucao.domain.exception;

import java.util.UUID;

public class TentativaNaoEncontradaException extends ExecucaoDomainException {

    public TentativaNaoEncontradaException(UUID tentativaId) {
        super("Tentativa de simulado não encontrada: " + tentativaId);
    }
}
