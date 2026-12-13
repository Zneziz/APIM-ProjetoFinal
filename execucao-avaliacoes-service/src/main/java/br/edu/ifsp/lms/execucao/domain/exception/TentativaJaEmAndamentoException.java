package br.edu.ifsp.lms.execucao.domain.exception;

public class TentativaJaEmAndamentoException extends ExecucaoDomainException {

    public TentativaJaEmAndamentoException() {
        super("O aluno já possui uma tentativa em andamento para este simulado.");
    }
}
