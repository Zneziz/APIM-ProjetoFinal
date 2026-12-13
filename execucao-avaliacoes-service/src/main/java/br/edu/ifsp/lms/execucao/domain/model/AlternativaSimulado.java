package br.edu.ifsp.lms.execucao.domain.model;

import br.edu.ifsp.lms.execucao.domain.exception.SimuladoInvalidoException;

import java.util.Objects;
import java.util.UUID;

public final class AlternativaSimulado {

    private final UUID alternativaId;
    private final String texto;

    public AlternativaSimulado(UUID alternativaId, String texto) {
        if (alternativaId == null) {
            throw new SimuladoInvalidoException("Alternativa deve possuir identificador.");
        }
        if (texto == null || texto.isBlank()) {
            throw new SimuladoInvalidoException("Alternativa não pode possuir texto vazio.");
        }
        this.alternativaId = alternativaId;
        this.texto = texto;
    }

    public UUID getAlternativaId() {
        return alternativaId;
    }

    public String getTexto() {
        return texto;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof AlternativaSimulado that)) return false;
        return Objects.equals(alternativaId, that.alternativaId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(alternativaId);
    }
}
