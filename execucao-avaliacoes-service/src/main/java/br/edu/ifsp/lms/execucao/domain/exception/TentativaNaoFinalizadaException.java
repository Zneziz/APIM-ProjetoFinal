package br.edu.ifsp.lms.execucao.domain.exception;

public class TentativaNaoFinalizadaException extends ExecucaoDomainException {

    public TentativaNaoFinalizadaException() {
        super("A tentativa ainda está em andamento e não pode ser corrigida.");
    }
}
