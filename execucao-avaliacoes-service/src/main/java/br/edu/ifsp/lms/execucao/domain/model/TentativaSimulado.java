package br.edu.ifsp.lms.execucao.domain.model;

import br.edu.ifsp.lms.execucao.domain.exception.JanelaSimuladoFechadaException;
import br.edu.ifsp.lms.execucao.domain.exception.PrazoExpiradoException;
import br.edu.ifsp.lms.execucao.domain.exception.QuestoesEmBrancoNaoConfirmadasException;
import br.edu.ifsp.lms.execucao.domain.exception.TentativaJaFinalizadaException;

import java.time.Instant;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public final class TentativaSimulado {

    private final UUID id;
    private final UUID simuladoId;
    private final UUID alunoId;
    private StatusTentativa status;
    private final Instant iniciadaEm;
    private final Instant prazoLimite;
    private Instant submetidaEm;
    private boolean confirmadaComQuestoesEmBranco;
    private final Map<UUID, RespostaAluno> respostas;

    private TentativaSimulado(
            UUID id,
            UUID simuladoId,
            UUID alunoId,
            StatusTentativa status,
            Instant iniciadaEm,
            Instant prazoLimite,
            Instant submetidaEm,
            boolean confirmadaComQuestoesEmBranco,
            Map<UUID, RespostaAluno> respostas
    ) {
        this.id = Objects.requireNonNull(id, "id é obrigatório");
        this.simuladoId = Objects.requireNonNull(simuladoId, "simuladoId é obrigatório");
        this.alunoId = Objects.requireNonNull(alunoId, "alunoId é obrigatório");
        this.status = Objects.requireNonNull(status, "status é obrigatório");
        this.iniciadaEm = Objects.requireNonNull(iniciadaEm, "iniciadaEm é obrigatório");
        this.prazoLimite = prazoLimite;
        this.submetidaEm = submetidaEm;
        this.confirmadaComQuestoesEmBranco = confirmadaComQuestoesEmBranco;
        this.respostas = new LinkedHashMap<>(respostas);
    }

    public static TentativaSimulado iniciar(SimuladoConfigurado simulado, UUID alunoId, Instant agora) {
        Objects.requireNonNull(simulado, "simulado é obrigatório");
        Objects.requireNonNull(alunoId, "alunoId é obrigatório");
        Objects.requireNonNull(agora, "agora é obrigatório");

        if (!simulado.estaComJanelaAberta(agora)) {
            throw new JanelaSimuladoFechadaException(
                    "A janela do simulado não está aberta para início neste momento.");
        }

        return new TentativaSimulado(
                UUID.randomUUID(),
                simulado.getSimuladoId(),
                alunoId,
                StatusTentativa.INICIADA,
                agora,
                simulado.getJanelaFim(),
                null,
                false,
                Map.of()
        );
    }

    public static TentativaSimulado reconstruir(
            UUID id,
            UUID simuladoId,
            UUID alunoId,
            StatusTentativa status,
            Instant iniciadaEm,
            Instant prazoLimite,
            Instant submetidaEm,
            boolean confirmadaComQuestoesEmBranco,
            Map<UUID, RespostaAluno> respostas
    ) {
        return new TentativaSimulado(
                id,
                simuladoId,
                alunoId,
                status,
                iniciadaEm,
                prazoLimite,
                submetidaEm,
                confirmadaComQuestoesEmBranco,
                respostas == null ? Map.of() : respostas
        );
    }

    public void registrarRespostas(
            SimuladoConfigurado simulado,
            Map<UUID, UUID> novasRespostas,
            Instant agora
    ) {
        exigirEmAndamentoEDentroDoPrazo(agora);
        if (novasRespostas == null || novasRespostas.isEmpty()) {
            return;
        }
        for (Map.Entry<UUID, UUID> entry : novasRespostas.entrySet()) {
            UUID questaoId = entry.getKey();
            UUID alternativaId = entry.getValue();
            simulado.validarResposta(questaoId, alternativaId);
            respostas.put(questaoId, new RespostaAluno(questaoId, alternativaId, agora));
        }
    }

    public void submeter(
            SimuladoConfigurado simulado,
            boolean confirmarComQuestoesEmBranco,
            Instant agora
    ) {
        exigirEmAndamentoEDentroDoPrazo(agora);

        int questoesEmBranco = simulado.totalQuestoes() - respostas.size();
        if (questoesEmBranco > 0 && !confirmarComQuestoesEmBranco) {
            throw new QuestoesEmBrancoNaoConfirmadasException(questoesEmBranco);
        }

        this.status = StatusTentativa.SUBMETIDA;
        this.submetidaEm = agora;
        this.confirmadaComQuestoesEmBranco = questoesEmBranco > 0;
    }

    public boolean expirarSePrazoVencido(Instant agora) {
        if (status == StatusTentativa.INICIADA && prazoLimite != null && agora.isAfter(prazoLimite)) {
            this.status = StatusTentativa.EXPIRADA;
            return true;
        }
        return false;
    }

    private void exigirEmAndamentoEDentroDoPrazo(Instant agora) {
        if (status != StatusTentativa.INICIADA) {
            throw new TentativaJaFinalizadaException();
        }
        if (expirarSePrazoVencido(agora)) {
            throw new PrazoExpiradoException();
        }
    }

    public UUID getId() {
        return id;
    }

    public UUID getSimuladoId() {
        return simuladoId;
    }

    public UUID getAlunoId() {
        return alunoId;
    }

    public StatusTentativa getStatus() {
        return status;
    }

    public Instant getIniciadaEm() {
        return iniciadaEm;
    }

    public Instant getPrazoLimite() {
        return prazoLimite;
    }

    public Instant getSubmetidaEm() {
        return submetidaEm;
    }

    public boolean isConfirmadaComQuestoesEmBranco() {
        return confirmadaComQuestoesEmBranco;
    }

    public Map<UUID, RespostaAluno> getRespostas() {
        return Collections.unmodifiableMap(respostas);
    }
}
