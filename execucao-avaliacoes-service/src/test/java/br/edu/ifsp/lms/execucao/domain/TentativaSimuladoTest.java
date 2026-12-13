package br.edu.ifsp.lms.execucao.domain;

import br.edu.ifsp.lms.execucao.domain.exception.*;
import br.edu.ifsp.lms.execucao.domain.model.*;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.*;

import static org.assertj.core.api.Assertions.*;

class TentativaSimuladoTest {

    private static final UUID DISCIPLINA_ID = UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa");
    private static final UUID ALUNO_ID = UUID.fromString("bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb");
    private static final Instant T0 = Instant.parse("2026-12-01T10:00:00Z");
    private static final Instant T_FIM = Instant.parse("2026-12-01T12:00:00Z");

    private SimuladoConfigurado criarSimuladoValido(UUID q1Id, UUID a1Correta, UUID q2Id, UUID a2Correta) {
        return new SimuladoConfigurado(
                UUID.randomUUID(),
                DISCIPLINA_ID,
                "Simulado Cálculo I",
                T0,
                T_FIM,
                List.of(
                        new QuestaoSimulado(q1Id, "Derivada de x^2?", List.of(
                                new AlternativaSimulado(a1Correta, "2x"),
                                new AlternativaSimulado(UUID.randomUUID(), "x")
                        )),
                        new QuestaoSimulado(q2Id, "Integral de 2x?", List.of(
                                new AlternativaSimulado(a2Correta, "x^2 + C"),
                                new AlternativaSimulado(UUID.randomUUID(), "2")
                        ))
                )
        );
    }

    @Test
    void deveValidarConstrucaoDoSimuladoEQuestoes() {
        UUID q1 = UUID.randomUUID();
        assertThatThrownBy(() -> new SimuladoConfigurado(null, DISCIPLINA_ID, "T", T0, T_FIM, List.of()))
                .isInstanceOf(SimuladoInvalidoException.class);
        assertThatThrownBy(() -> new SimuladoConfigurado(UUID.randomUUID(), null, "T", T0, T_FIM, List.of()))
                .isInstanceOf(SimuladoInvalidoException.class);
        assertThatThrownBy(() -> new SimuladoConfigurado(UUID.randomUUID(), DISCIPLINA_ID, " ", T0, T_FIM, List.of()))
                .isInstanceOf(SimuladoInvalidoException.class);
        assertThatThrownBy(() -> new SimuladoConfigurado(UUID.randomUUID(), DISCIPLINA_ID, "T", T0, T_FIM, List.of()))
                .isInstanceOf(SimuladoInvalidoException.class);
        assertThatThrownBy(() -> new SimuladoConfigurado(
                UUID.randomUUID(), DISCIPLINA_ID, "T", T_FIM, T0,
                List.of(new QuestaoSimulado(q1, "Q1", List.of(
                        new AlternativaSimulado(UUID.randomUUID(), "A"),
                        new AlternativaSimulado(UUID.randomUUID(), "B")
                )))
        )).isInstanceOf(SimuladoInvalidoException.class);
    }

    @Test
    void deveRecusarInicioComJanelaFechadaAntesOuDepois() {
        UUID q1 = UUID.randomUUID();
        UUID a1 = UUID.randomUUID();
        UUID q2 = UUID.randomUUID();
        UUID a2 = UUID.randomUUID();
        SimuladoConfigurado simulado = criarSimuladoValido(q1, a1, q2, a2);

        assertThatThrownBy(() -> TentativaSimulado.iniciar(simulado, ALUNO_ID, T0.minusSeconds(1)))
                .isInstanceOf(JanelaSimuladoFechadaException.class);
        assertThatThrownBy(() -> TentativaSimulado.iniciar(simulado, ALUNO_ID, T_FIM.plusSeconds(1)))
                .isInstanceOf(JanelaSimuladoFechadaException.class);
    }

    @Test
    void deveRegistrarRespostasValidarInvalidasESubmeterComOuSemConfirmacao() {
        UUID q1 = UUID.randomUUID();
        UUID a1 = UUID.randomUUID();
        UUID q2 = UUID.randomUUID();
        UUID a2 = UUID.randomUUID();
        SimuladoConfigurado simulado = criarSimuladoValido(q1, a1, q2, a2);

        TentativaSimulado tentativa = TentativaSimulado.iniciar(simulado, ALUNO_ID, T0.plusSeconds(60));

        assertThatThrownBy(() -> tentativa.registrarRespostas(simulado, Map.of(UUID.randomUUID(), a1), T0.plusSeconds(90)))
                .isInstanceOf(RespostaInvalidaException.class);
        assertThatThrownBy(() -> tentativa.registrarRespostas(simulado, Map.of(q1, UUID.randomUUID()), T0.plusSeconds(90)))
                .isInstanceOf(RespostaInvalidaException.class);

        tentativa.registrarRespostas(simulado, Map.of(q1, a1), T0.plusSeconds(120));
        assertThat(tentativa.getRespostas()).hasSize(1);

        assertThatThrownBy(() -> tentativa.submeter(simulado, false, T0.plusSeconds(150)))
                .isInstanceOf(QuestoesEmBrancoNaoConfirmadasException.class)
                .hasMessage("Você deixou 1 questões em branco. Deseja enviar mesmo assim?");

        tentativa.submeter(simulado, true, T0.plusSeconds(180));
        assertThat(tentativa.getStatus()).isEqualTo(StatusTentativa.SUBMETIDA);
        assertThat(tentativa.isConfirmadaComQuestoesEmBranco()).isTrue();
        assertThat(tentativa.getSubmetidaEm()).isEqualTo(T0.plusSeconds(180));

        assertThatThrownBy(() -> tentativa.registrarRespostas(simulado, Map.of(q2, a2), T0.plusSeconds(200)))
                .isInstanceOf(TentativaJaFinalizadaException.class);
    }

    @Test
    void deveSubmeterSemAvisoQuandoTodasQuestoesRespondidasEExpirarQuandoPrazoVencer() {
        UUID q1 = UUID.randomUUID();
        UUID a1 = UUID.randomUUID();
        UUID q2 = UUID.randomUUID();
        UUID a2 = UUID.randomUUID();
        SimuladoConfigurado simulado = criarSimuladoValido(q1, a1, q2, a2);

        TentativaSimulado completa = TentativaSimulado.iniciar(simulado, ALUNO_ID, T0.plusSeconds(10));
        completa.registrarRespostas(simulado, Map.of(q1, a1, q2, a2), T0.plusSeconds(20));
        completa.submeter(simulado, false, T0.plusSeconds(30));
        assertThat(completa.isConfirmadaComQuestoesEmBranco()).isFalse();

        TentativaSimulado expirada = TentativaSimulado.iniciar(simulado, ALUNO_ID, T0.plusSeconds(10));
        assertThatThrownBy(() -> expirada.registrarRespostas(simulado, Map.of(q1, a1), T_FIM.plusSeconds(5)))
                .isInstanceOf(PrazoExpiradoException.class);
        assertThat(expirada.getStatus()).isEqualTo(StatusTentativa.EXPIRADA);

        TentativaSimulado outra = TentativaSimulado.iniciar(simulado, ALUNO_ID, T0.plusSeconds(10));
        assertThat(outra.expirarSePrazoVencido(T_FIM)).isFalse();
        assertThat(outra.expirarSePrazoVencido(T_FIM.plusSeconds(1))).isTrue();
        assertThat(outra.getStatus()).isEqualTo(StatusTentativa.EXPIRADA);
    }
}
