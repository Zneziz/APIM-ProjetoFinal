package br.edu.ifsp.lms.execucao.domain.model;

import br.edu.ifsp.lms.execucao.domain.exception.SimuladoInvalidoException;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public final class QuestaoSimulado {

    private final UUID questaoId;
    private final String enunciado;
    private final List<AlternativaSimulado> alternativas;

    public QuestaoSimulado(UUID questaoId, String enunciado, List<AlternativaSimulado> alternativas) {
        if (questaoId == null) {
            throw new SimuladoInvalidoException("Questão deve possuir identificador.");
        }
        if (enunciado == null || enunciado.isBlank()) {
            throw new SimuladoInvalidoException("Questão deve possuir enunciado.");
        }
        if (alternativas == null || alternativas.size() < 2 || alternativas.size() > 5) {
            throw new SimuladoInvalidoException("Cada questão deve possuir entre 2 e 5 alternativas.");
        }
        this.questaoId = questaoId;
        this.enunciado = enunciado;
        this.alternativas = List.copyOf(alternativas);
    }

    public boolean possuiAlternativa(UUID alternativaId) {
        if (alternativaId == null) {
            return false;
        }
        return alternativas.stream().anyMatch(alt -> alt.getAlternativaId().equals(alternativaId));
    }

    public UUID getQuestaoId() {
        return questaoId;
    }

    public String getEnunciado() {
        return enunciado;
    }

    public List<AlternativaSimulado> getAlternativas() {
        return Collections.unmodifiableList(alternativas);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof QuestaoSimulado that)) return false;
        return Objects.equals(questaoId, that.questaoId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(questaoId);
    }
}
