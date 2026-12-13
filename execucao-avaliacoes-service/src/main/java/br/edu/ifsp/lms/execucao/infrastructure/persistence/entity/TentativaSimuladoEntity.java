package br.edu.ifsp.lms.execucao.infrastructure.persistence.entity;

import br.edu.ifsp.lms.execucao.domain.model.StatusTentativa;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "exec_tentativas_simulado")
public class TentativaSimuladoEntity {

    @Id
    @Column(name = "id", nullable = false)
    private UUID id;

    @Column(name = "simulado_id", nullable = false)
    private UUID simuladoId;

    @Column(name = "aluno_id", nullable = false)
    private UUID alunoId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private StatusTentativa status;

    @Column(name = "iniciada_em", nullable = false)
    private Instant iniciadaEm;

    @Column(name = "prazo_limite")
    private Instant prazoLimite;

    @Column(name = "submetida_em")
    private Instant submetidaEm;

    @Column(name = "confirmada_com_questoes_em_branco", nullable = false)
    private boolean confirmadaComQuestoesEmBranco;

    @OneToMany(mappedBy = "tentativa", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<RespostaTentativaEntity> respostas = new ArrayList<>();

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getSimuladoId() {
        return simuladoId;
    }

    public void setSimuladoId(UUID simuladoId) {
        this.simuladoId = simuladoId;
    }

    public UUID getAlunoId() {
        return alunoId;
    }

    public void setAlunoId(UUID alunoId) {
        this.alunoId = alunoId;
    }

    public StatusTentativa getStatus() {
        return status;
    }

    public void setStatus(StatusTentativa status) {
        this.status = status;
    }

    public Instant getIniciadaEm() {
        return iniciadaEm;
    }

    public void setIniciadaEm(Instant iniciadaEm) {
        this.iniciadaEm = iniciadaEm;
    }

    public Instant getPrazoLimite() {
        return prazoLimite;
    }

    public void setPrazoLimite(Instant prazoLimite) {
        this.prazoLimite = prazoLimite;
    }

    public Instant getSubmetidaEm() {
        return submetidaEm;
    }

    public void setSubmetidaEm(Instant submetidaEm) {
        this.submetidaEm = submetidaEm;
    }

    public boolean isConfirmadaComQuestoesEmBranco() {
        return confirmadaComQuestoesEmBranco;
    }

    public void setConfirmadaComQuestoesEmBranco(boolean confirmadaComQuestoesEmBranco) {
        this.confirmadaComQuestoesEmBranco = confirmadaComQuestoesEmBranco;
    }

    public List<RespostaTentativaEntity> getRespostas() {
        return respostas;
    }

    public void setRespostas(List<RespostaTentativaEntity> respostas) {
        this.respostas = respostas;
    }
}
