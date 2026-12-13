package br.edu.ifsp.lms.execucao.domain.model;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public final class RespostaAluno {

    private final UUID questaoId;
    private final UUID alternativaId;
    private final Instant respondidaEm;

    public RespostaAluno(UUID questaoId, UUID alternativaId, Instant respondidaEm) {
        this.questaoId = Objects.requireNonNull(questaoId, "questaoId é obrigatório");
        this.alternativaId = Objects.requireNonNull(alternativaId, "alternativaId é obrigatório");
        this.respondidaEm = Objects.requireNonNull(respondidaEm, "respondidaEm é obrigatório");
    }

    public UUID getQuestaoId() {
        return questaoId;
    }

    public UUID getAlternativaId() {
        return alternativaId;
    }

    public Instant getRespondidaEm() {
        return respondidaEm;
    }
}
