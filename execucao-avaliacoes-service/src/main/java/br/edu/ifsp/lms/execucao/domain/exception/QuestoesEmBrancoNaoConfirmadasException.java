package br.edu.ifsp.lms.execucao.domain.exception;

public class QuestoesEmBrancoNaoConfirmadasException extends ExecucaoDomainException {

    private final int quantidadeEmBranco;

    public QuestoesEmBrancoNaoConfirmadasException(int quantidadeEmBranco) {
        super("Você deixou " + quantidadeEmBranco + " questões em branco. Deseja enviar mesmo assim?");
        this.quantidadeEmBranco = quantidadeEmBranco;
    }

    public int getQuantidadeEmBranco() {
        return quantidadeEmBranco;
    }
}
