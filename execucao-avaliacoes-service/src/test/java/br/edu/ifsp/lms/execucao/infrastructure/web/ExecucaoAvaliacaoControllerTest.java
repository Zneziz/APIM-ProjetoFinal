package br.edu.ifsp.lms.execucao.infrastructure.web;

import br.edu.ifsp.lms.config.GlobalExceptionHandler;
import br.edu.ifsp.lms.execucao.api.*;
import br.edu.ifsp.lms.execucao.application.usecase.*;
import br.edu.ifsp.lms.execucao.domain.exception.*;
import br.edu.ifsp.lms.execucao.domain.model.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.*;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ExecucaoAvaliacaoController.class)
@Import({ExecucaoExceptionHandler.class, GlobalExceptionHandler.class})
class ExecucaoAvaliacaoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ExecucaoAvaliacaoPort execucaoPort;

    @MockitoBean
    private IniciarTentativaUseCase iniciarTentativaUseCase;

    @MockitoBean
    private SalvarRespostasUseCase salvarRespostasUseCase;

    @MockitoBean
    private SubmeterTentativaUseCase submeterTentativaUseCase;

    @MockitoBean
    private ConsultarTentativaUseCase consultarTentativaUseCase;

    @MockitoBean
    private ExpirarTentativasVencidasUseCase expirarTentativasVencidasUseCase;

    private TentativaSimulado tentativaExemplo(UUID tentativaId, UUID simuladoId, UUID alunoId, StatusTentativa status) {
        return TentativaSimulado.reconstruir(
                tentativaId,
                simuladoId,
                alunoId,
                status,
                Instant.parse("2026-12-01T10:00:00Z"),
                Instant.parse("2026-12-01T12:00:00Z"),
                status == StatusTentativa.SUBMETIDA ? Instant.parse("2026-12-01T10:30:00Z") : null,
                false,
                Map.of()
        );
    }

    @Test
    void deveExecutarEndpointsDeExecucaoEMapearErrosDeDominio() throws Exception {
        UUID simuladoId = UUID.randomUUID();
        UUID tentativaId = UUID.randomUUID();
        UUID alunoId = UUID.randomUUID();

        when(execucaoPort.disponibilizarSimulado(any())).thenReturn(new SimuladoDisponibilizadoDto(
                simuladoId, UUID.randomUUID(), "Simulado I", null, null, 2));
        when(execucaoPort.possuiTentativasEmAndamento(simuladoId)).thenReturn(true);
        when(iniciarTentativaUseCase.executar(simuladoId, alunoId))
                .thenReturn(tentativaExemplo(tentativaId, simuladoId, alunoId, StatusTentativa.INICIADA));
        when(salvarRespostasUseCase.executar(eq(tentativaId), any()))
                .thenReturn(tentativaExemplo(tentativaId, simuladoId, alunoId, StatusTentativa.INICIADA));
        when(submeterTentativaUseCase.executar(tentativaId, false))
                .thenThrow(new QuestoesEmBrancoNaoConfirmadasException(2));
        when(submeterTentativaUseCase.executar(tentativaId, true))
                .thenReturn(tentativaExemplo(tentativaId, simuladoId, alunoId, StatusTentativa.SUBMETIDA));
        when(consultarTentativaUseCase.executar(tentativaId))
                .thenReturn(tentativaExemplo(tentativaId, simuladoId, alunoId, StatusTentativa.SUBMETIDA));
        when(execucaoPort.obterTentativaParaCorrecao(tentativaId)).thenReturn(new TentativaParaCorrecaoDto(
                tentativaId, simuladoId, alunoId, "SUBMETIDA", Instant.now(), Instant.now(), false, List.of()));
        when(expirarTentativasVencidasUseCase.executar()).thenReturn(List.of(tentativaId));

        mockMvc.perform(post("/api/execucao/simulados")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"simuladoId\":\"" + simuladoId + "\",\"disciplinaId\":\"" + UUID.randomUUID()
                                + "\",\"titulo\":\"Simulado I\",\"questoes\":[]}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.totalQuestoes").value(2));

        mockMvc.perform(get("/api/execucao/simulados/{id}/tentativas-em-andamento", simuladoId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.possuiTentativasEmAndamento").value(true));

        mockMvc.perform(post("/api/execucao/simulados/{id}/tentativas", simuladoId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"alunoId\":\"" + alunoId + "\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("INICIADA"));

        mockMvc.perform(post("/api/execucao/simulados/{id}/tentativas", simuladoId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value("VALIDACAO_REQUISICAO"));

        mockMvc.perform(put("/api/execucao/tentativas/{id}/respostas", tentativaId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"respostas\":{}}"))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/execucao/tentativas/{id}/submeter", tentativaId))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.erro").value("QUESTOES_EM_BRANCO"))
                .andExpect(jsonPath("$.questoesEmBranco").value(2));

        mockMvc.perform(post("/api/execucao/tentativas/{id}/submeter", tentativaId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"confirmarComQuestoesEmBranco\":true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SUBMETIDA"));

        mockMvc.perform(get("/api/execucao/tentativas/{id}", tentativaId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tentativaId").value(tentativaId.toString()));

        mockMvc.perform(get("/api/execucao/tentativas/{id}/para-correcao", tentativaId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SUBMETIDA"));

        mockMvc.perform(post("/api/execucao/tentativas/expirar"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalExpiradas").value(1));
    }

    @Test
    void deveRetornar404E409ParaConflitosENaoEncontrado() throws Exception {
        UUID simuladoId = UUID.randomUUID();
        UUID tentativaId = UUID.randomUUID();
        UUID alunoId = UUID.randomUUID();

        when(consultarTentativaUseCase.executar(tentativaId))
                .thenThrow(new TentativaNaoEncontradaException(tentativaId));
        when(iniciarTentativaUseCase.executar(simuladoId, alunoId))
                .thenThrow(new TentativaJaEmAndamentoException());

        mockMvc.perform(get("/api/execucao/tentativas/{id}", tentativaId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.erro").value("NAO_ENCONTRADO"));

        mockMvc.perform(post("/api/execucao/simulados/{id}/tentativas", simuladoId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"alunoId\":\"" + alunoId + "\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.erro").value("CONFLITO_ESTADO"));
    }
}
