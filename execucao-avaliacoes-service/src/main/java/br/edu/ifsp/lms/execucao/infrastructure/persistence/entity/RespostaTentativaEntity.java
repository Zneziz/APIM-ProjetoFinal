package br.edu.ifsp.lms.execucao.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "exec_respostas_tentativa")
public class RespostaTentativaEntity {

    @Id
    @Column(name = "id", nullable = false)
    private UUID id;

    @Column(name = "questao_id", nullable = false)
    private UUID questaoId;

    @Column(name = "alternativa_id", nullable = false)
    private UUID alternativaId;

    @Column(name = "respondida_em", nullable = false)
    private Instant respondidaEm;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tentativa_id", nullable = false)
    private TentativaSimuladoEntity tentativa;

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getQuestaoId() {
        return questaoId;
    }

    public void setQuestaoId(UUID questaoId) {
        this.questaoId = questaoId;
    }

    public UUID getAlternativaId() {
        return alternativaId;
    }

    public void setAlternativaId(UUID alternativaId) {
        this.alternativaId = alternativaId;
    }

    public Instant getRespondidaEm() {
        return respondidaEm;
    }

    public void setRespondidaEm(Instant respondidaEm) {
        this.respondidaEm = respondidaEm;
    }

    public TentativaSimuladoEntity getTentativa() {
        return tentativa;
    }

    public void setTentativa(TentativaSimuladoEntity tentativa) {
        this.tentativa = tentativa;
    }
}
