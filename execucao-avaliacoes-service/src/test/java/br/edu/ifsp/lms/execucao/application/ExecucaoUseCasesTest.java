package br.edu.ifsp.lms.execucao.application;

import br.edu.ifsp.lms.execucao.api.*;
import br.edu.ifsp.lms.execucao.application.gateway.*;
import br.edu.ifsp.lms.execucao.application.usecase.*;
import br.edu.ifsp.lms.execucao.domain.exception.*;
import br.edu.ifsp.lms.execucao.domain.model.*;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.*;

import static org.assertj.core.api.Assertions.*;

class ExecucaoUseCasesTest {

    private static final Instant T0 = Instant.parse("2026-12-01T10:00:00Z");
    private static final Instant T_FIM = Instant.parse("2026-12-01T12:00:00Z");

    private static class FakeSimuladoGateway implements SimuladoConfiguradoGateway {
        private final Map<UUID, SimuladoConfigurado> store = new HashMap<>();

        @Override
        public SimuladoConfigurado salvar(SimuladoConfigurado simulado) {
            store.put(simulado.getSimuladoId(), simulado);
            return simulado;
        }

        @Override
        public Optional<SimuladoConfigurado> buscarPorId(UUID simuladoId) {
            return Optional.ofNullable(store.get(simuladoId));
        }
    }

    private static class FakeTentativaGateway implements TentativaSimuladoGateway {
        private final Map<UUID, TentativaSimulado> store = new LinkedHashMap<>();

        @Override
        public TentativaSimulado salvar(TentativaSimulado tentativa) {
            store.put(tentativa.getId(), tentativa);
            return tentativa;
        }

        @Override
        public Optional<TentativaSimulado> buscarPorId(UUID tentativaId) {
            return Optional.ofNullable(store.get(tentativaId));
        }

        @Override
        public boolean existeTentativaEmAndamento(UUID simuladoId, UUID alunoId) {
            return store.values().stream()
                    .anyMatch(t -> t.getSimuladoId().equals(simuladoId)
                            && t.getAlunoId().equals(alunoId)
                            && t.getStatus() == StatusTentativa.INICIADA);
        }

        @Override
        public boolean existeQualquerTentativaEmAndamento(UUID simuladoId) {
            return store.values().stream()
                    .anyMatch(t -> t.getSimuladoId().equals(simuladoId) && t.getStatus() == StatusTentativa.INICIADA);
        }

        @Override
        public List<TentativaSimulado> buscarTentativasIniciadasComPrazoVencido(Instant agora) {
            return store.values().stream()
                    .filter(t -> t.getStatus() == StatusTentativa.INICIADA
                            && t.getPrazoLimite() != null
                            && agora.isAfter(t.getPrazoLimite()))
                    .toList();
        }
    }

    private static class MutableRelogio implements RelogioGateway {
        private Instant agora;

        MutableRelogio(Instant inicial) {
            this.agora = inicial;
        }

        void avancarPara(Instant novoInstante) {
            this.agora = novoInstante;
        }

        @Override
        public Instant agora() {
            return agora;
        }
    }

    @Test
    void deveExecutarCicloCompletoDosUseCasesComRelogioControlado() {
        FakeSimuladoGateway simuladoGw = new FakeSimuladoGateway();
        FakeTentativaGateway tentativaGw = new FakeTentativaGateway();
        MutableRelogio relogio = new MutableRelogio(T0.plusSeconds(300));

        DisponibilizarSimuladoUseCase disponibilizarUc = new DisponibilizarSimuladoUseCase(simuladoGw);
        IniciarTentativaUseCase iniciarUc = new IniciarTentativaUseCase(simuladoGw, tentativaGw, relogio);
        SalvarRespostasUseCase salvarUc = new SalvarRespostasUseCase(simuladoGw, tentativaGw, relogio);
        SubmeterTentativaUseCase submeterUc = new SubmeterTentativaUseCase(simuladoGw, tentativaGw, relogio);
        ConsultarTentativaUseCase consultarUc = new ConsultarTentativaUseCase(tentativaGw);
        ObterTentativaParaCorrecaoUseCase correcaoUc = new ObterTentativaParaCorrecaoUseCase(tentativaGw);
        ExpirarTentativasVencidasUseCase expirarUc = new ExpirarTentativasVencidasUseCase(tentativaGw, relogio);

        UUID simuladoId = UUID.randomUUID();
        UUID q1 = UUID.randomUUID();
        UUID a1 = UUID.randomUUID();
        UUID q2 = UUID.randomUUID();
        UUID a2 = UUID.randomUUID();
        UUID aluno1 = UUID.randomUUID();
        UUID aluno2 = UUID.randomUUID();

        SimuladoDisponibilizadoDto disponibilizado = disponibilizarUc.executar(new DisponibilizarSimuladoCommand(
                simuladoId,
                UUID.randomUUID(),
                "Simulado Álgebra",
                T0,
                T_FIM,
                List.of(
                        new QuestaoDisponibilizadaDto(q1, "Q1", List.of(
                                new AlternativaDisponibilizadaDto(a1, "A1"),
                                new AlternativaDisponibilizadaDto(UUID.randomUUID(), "A1b")
                        )),
                        new QuestaoDisponibilizadaDto(q2, "Q2", List.of(
                                new AlternativaDisponibilizadaDto(a2, "A2"),
                                new AlternativaDisponibilizadaDto(UUID.randomUUID(), "A2b")
                        ))
                )
        ));
        assertThat(disponibilizado.totalQuestoes()).isEqualTo(2);

        TentativaSimulado t1 = iniciarUc.executar(simuladoId, aluno1);
        assertThatThrownBy(() -> iniciarUc.executar(simuladoId, aluno1))
                .isInstanceOf(TentativaJaEmAndamentoException.class);
        assertThatThrownBy(() -> correcaoUc.executar(t1.getId()))
                .isInstanceOf(TentativaNaoFinalizadaException.class);

        salvarUc.executar(t1.getId(), Map.of(q1, a1));
        assertThatThrownBy(() -> submeterUc.executar(t1.getId(), false))
                .isInstanceOf(QuestoesEmBrancoNaoConfirmadasException.class);

        submeterUc.executar(t1.getId(), true);
        assertThat(consultarUc.executar(t1.getId()).getStatus()).isEqualTo(StatusTentativa.SUBMETIDA);
        assertThat(correcaoUc.executar(t1.getId()).respostas()).hasSize(1);

        TentativaSimulado t2 = iniciarUc.executar(simuladoId, aluno2);
        relogio.avancarPara(T_FIM.plusSeconds(60));
        assertThatThrownBy(() -> salvarUc.executar(t2.getId(), Map.of(q1, a1)))
                .isInstanceOf(PrazoExpiradoException.class);
        assertThat(consultarUc.executar(t2.getId()).getStatus()).isEqualTo(StatusTentativa.EXPIRADA);

        relogio.avancarPara(T0.plusSeconds(600));
        TentativaSimulado t3 = iniciarUc.executar(simuladoId, UUID.randomUUID());
        relogio.avancarPara(T_FIM.plusSeconds(120));
        List<UUID> expiradas = expirarUc.executar();
        assertThat(expiradas).containsExactly(t3.getId());
        assertThat(correcaoUc.executar(t3.getId()).status()).isEqualTo("EXPIRADA");
    }

    @Test
    void deveLancarExcecaoParaSimuladoOuTentativaInexistente() {
        FakeSimuladoGateway simuladoGw = new FakeSimuladoGateway();
        FakeTentativaGateway tentativaGw = new FakeTentativaGateway();
        MutableRelogio relogio = new MutableRelogio(T0);

        IniciarTentativaUseCase iniciarUc = new IniciarTentativaUseCase(simuladoGw, tentativaGw, relogio);
        ConsultarTentativaUseCase consultarUc = new ConsultarTentativaUseCase(tentativaGw);

        assertThatThrownBy(() -> iniciarUc.executar(UUID.randomUUID(), UUID.randomUUID()))
                .isInstanceOf(SimuladoNaoEncontradoException.class);
        assertThatThrownBy(() -> consultarUc.executar(UUID.randomUUID()))
                .isInstanceOf(TentativaNaoEncontradaException.class);
    }
}
