package br.edu.ifsp.lms.execucao.domain.exception;

public class TentativaJaFinalizadaException extends ExecucaoDomainException {

    public TentativaJaFinalizadaException() {
        super("Esta tentativa já foi finalizada e não aceita novas alterações.");
    }
}
