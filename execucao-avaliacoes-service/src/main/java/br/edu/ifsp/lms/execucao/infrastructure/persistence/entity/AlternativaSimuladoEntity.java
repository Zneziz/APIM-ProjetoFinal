package br.edu.ifsp.lms.execucao.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "exec_alternativas_simulado")
public class AlternativaSimuladoEntity {

    @Id
    @Column(name = "id", nullable = false)
    private UUID id;

    @Column(name = "alternativa_id", nullable = false)
    private UUID alternativaId;

    @Column(name = "texto", nullable = false, length = 1000)
    private String texto;

    @Column(name = "ordem", nullable = false)
    private int ordem;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "questao_entity_id", nullable = false)
    private QuestaoSimuladoEntity questao;

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getAlternativaId() {
        return alternativaId;
    }

    public void setAlternativaId(UUID alternativaId) {
        this.alternativaId = alternativaId;
    }

    public String getTexto() {
        return texto;
    }

    public void setTexto(String texto) {
        this.texto = texto;
    }

    public int getOrdem() {
        return ordem;
    }

    public void setOrdem(int ordem) {
        this.ordem = ordem;
    }

    public QuestaoSimuladoEntity getQuestao() {
        return questao;
    }

    public void setQuestao(QuestaoSimuladoEntity questao) {
        this.questao = questao;
    }
}
