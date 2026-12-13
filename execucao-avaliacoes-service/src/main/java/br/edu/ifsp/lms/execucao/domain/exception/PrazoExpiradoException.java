package br.edu.ifsp.lms.execucao.domain.exception;

public class PrazoExpiradoException extends ExecucaoDomainException {

    public PrazoExpiradoException() {
        super("Prazo de entrega expirado. A tentativa foi encerrada.");
    }
}
