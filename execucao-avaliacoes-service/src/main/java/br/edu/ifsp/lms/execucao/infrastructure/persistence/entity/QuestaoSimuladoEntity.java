package br.edu.ifsp.lms.execucao.infrastructure.persistence.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "exec_questoes_simulado")
public class QuestaoSimuladoEntity {

    @Id
    @Column(name = "id", nullable = false)
    private UUID id;

    @Column(name = "questao_id", nullable = false)
    private UUID questaoId;

    @Column(name = "enunciado", nullable = false, length = 2000)
    private String enunciado;

    @Column(name = "ordem", nullable = false)
    private int ordem;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "simulado_id", nullable = false)
    private SimuladoConfiguradoEntity simulado;

    @OneToMany(mappedBy = "questao", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("ordem ASC")
    private List<AlternativaSimuladoEntity> alternativas = new ArrayList<>();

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

    public String getEnunciado() {
        return enunciado;
    }

    public void setEnunciado(String enunciado) {
        this.enunciado = enunciado;
    }

    public int getOrdem() {
        return ordem;
    }

    public void setOrdem(int ordem) {
        this.ordem = ordem;
    }

    public SimuladoConfiguradoEntity getSimulado() {
        return simulado;
    }

    public void setSimulado(SimuladoConfiguradoEntity simulado) {
        this.simulado = simulado;
    }

    public List<AlternativaSimuladoEntity> getAlternativas() {
        return alternativas;
    }

    public void setAlternativas(List<AlternativaSimuladoEntity> alternativas) {
        this.alternativas = alternativas;
    }
}
