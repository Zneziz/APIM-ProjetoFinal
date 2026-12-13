package br.edu.ifsp.lms.execucao.domain.model;

import br.edu.ifsp.lms.execucao.domain.exception.RespostaInvalidaException;
import br.edu.ifsp.lms.execucao.domain.exception.SimuladoInvalidoException;

import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

public final class SimuladoConfigurado {

    private final UUID simuladoId;
    private final UUID disciplinaId;
    private final String titulo;
    private final Instant janelaInicio;
    private final Instant janelaFim;
    private final List<QuestaoSimulado> questoes;
    private final Map<UUID, QuestaoSimulado> questoesPorId;

    public SimuladoConfigurado(
            UUID simuladoId,
            UUID disciplinaId,
            String titulo,
            Instant janelaInicio,
            Instant janelaFim,
            List<QuestaoSimulado> questoes
    ) {
        if (simuladoId == null) {
            throw new SimuladoInvalidoException("Simulado deve possuir identificador.");
        }
        if (disciplinaId == null) {
            throw new SimuladoInvalidoException("Simulado deve estar vinculado a uma disciplina.");
        }
        if (titulo == null || titulo.isBlank()) {
            throw new SimuladoInvalidoException("Simulado deve possuir título.");
        }
        if (questoes == null || questoes.isEmpty()) {
            throw new SimuladoInvalidoException("Simulado deve conter pelo menos uma questão.");
        }
        if (janelaInicio != null && janelaFim != null && janelaInicio.isAfter(janelaFim)) {
            throw new SimuladoInvalidoException("Data de início do simulado não pode ser posterior ao encerramento.");
        }
        this.simuladoId = simuladoId;
        this.disciplinaId = disciplinaId;
        this.titulo = titulo;
        this.janelaInicio = janelaInicio;
        this.janelaFim = janelaFim;
        this.questoes = List.copyOf(questoes);
        this.questoesPorId = this.questoes.stream()
                .collect(Collectors.toMap(QuestaoSimulado::getQuestaoId, Function.identity()));
    }

    public boolean estaComJanelaAberta(Instant agora) {
        if (janelaInicio != null && agora.isBefore(janelaInicio)) {
            return false;
        }
        return janelaFim == null || !agora.isAfter(janelaFim);
    }

    public void validarResposta(UUID questaoId, UUID alternativaId) {
        QuestaoSimulado questao = questoesPorId.get(questaoId);
        if (questao == null) {
            throw new RespostaInvalidaException("Questão não pertence a este simulado: " + questaoId);
        }
        if (!questao.possuiAlternativa(alternativaId)) {
            throw new RespostaInvalidaException(
                    "Alternativa " + alternativaId + " não pertence à questão " + questaoId);
        }
    }

    public int totalQuestoes() {
        return questoes.size();
    }

    public UUID getSimuladoId() {
        return simuladoId;
    }

    public UUID getDisciplinaId() {
        return disciplinaId;
    }

    public String getTitulo() {
        return titulo;
    }

    public Instant getJanelaInicio() {
        return janelaInicio;
    }

    public Instant getJanelaFim() {
        return janelaFim;
    }

    public List<QuestaoSimulado> getQuestoes() {
        return Collections.unmodifiableList(questoes);
    }
}
