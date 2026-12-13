package br.edu.ifsp.lms.execucao.infrastructure.persistence.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "exec_simulados_configurados")
public class SimuladoConfiguradoEntity {

    @Id
    @Column(name = "simulado_id", nullable = false)
    private UUID simuladoId;

    @Column(name = "disciplina_id", nullable = false)
    private UUID disciplinaId;

    @Column(name = "titulo", nullable = false, length = 200)
    private String titulo;

    @Column(name = "janela_inicio")
    private Instant janelaInicio;

    @Column(name = "janela_fim")
    private Instant janelaFim;

    @OneToMany(mappedBy = "simulado", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("ordem ASC")
    private List<QuestaoSimuladoEntity> questoes = new ArrayList<>();

    public UUID getSimuladoId() {
        return simuladoId;
    }

    public void setSimuladoId(UUID simuladoId) {
        this.simuladoId = simuladoId;
    }

    public UUID getDisciplinaId() {
        return disciplinaId;
    }

    public void setDisciplinaId(UUID disciplinaId) {
        this.disciplinaId = disciplinaId;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public Instant getJanelaInicio() {
        return janelaInicio;
    }

    public void setJanelaInicio(Instant janelaInicio) {
        this.janelaInicio = janelaInicio;
    }

    public Instant getJanelaFim() {
        return janelaFim;
    }

    public void setJanelaFim(Instant janelaFim) {
        this.janelaFim = janelaFim;
    }

    public List<QuestaoSimuladoEntity> getQuestoes() {
        return questoes;
    }

    public void setQuestoes(List<QuestaoSimuladoEntity> questoes) {
        this.questoes = questoes;
    }
}
