package br.edu.ifsp.lms.execucao.infrastructure.client;

import br.edu.ifsp.lms.execucao.api.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

import java.io.IOException;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

class ExecucaoAvaliacaoHttpClientTest {

    private MockRestServiceServer mockServer;
    private ExecucaoAvaliacaoHttpClient httpClient;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder().baseUrl("http://execucao-avaliacoes-service:8081");
        mockServer = MockRestServiceServer.bindTo(builder).build();
        objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());
        httpClient = new ExecucaoAvaliacaoHttpClient(builder.build(), new ExecucaoAclMapper(), objectMapper);
    }

    @Test
    void deveDisponibilizarSimuladoViaHttpETraduzirRespostaNaAcl() {
        UUID simuladoId = UUID.randomUUID();
        UUID disciplinaId = UUID.randomUUID();
        UUID questaoId = UUID.randomUUID();
        UUID altId = UUID.randomUUID();

        DisponibilizarSimuladoCommand command = new DisponibilizarSimuladoCommand(
                simuladoId,
                disciplinaId,
                "Simulado Derivadas",
                Instant.parse("2026-12-01T10:00:00Z"),
                Instant.parse("2026-12-20T23:59:59Z"),
                List.of(new QuestaoDisponibilizadaDto(
                        questaoId,
                        "Qual a derivada de x^2?",
                        List.of(new AlternativaDisponibilizadaDto(altId, "2x"))
                ))
        );

        String responseBody = """
                {
                  "simuladoId": "%s",
                  "disciplinaId": "%s",
                  "titulo": "Simulado Derivadas",
                  "janelaInicio": "2026-12-01T10:00:00Z",
                  "janelaFim": "2026-12-20T23:59:59Z",
                  "totalQuestoes": 1
                }
                """.formatted(simuladoId, disciplinaId);

        mockServer.expect(requestTo("http://execucao-avaliacoes-service:8081/api/execucao/simulados"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.simuladoId").value(simuladoId.toString()))
                .andExpect(jsonPath("$.questoes[0].questaoId").value(questaoId.toString()))
                .andRespond(withStatus(HttpStatus.CREATED)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(responseBody));

        SimuladoDisponibilizadoDto result = httpClient.disponibilizarSimulado(command);

        assertThat(result.simuladoId()).isEqualTo(simuladoId);
        assertThat(result.totalQuestoes()).isEqualTo(1);
        mockServer.verify();
    }

    @Test
    void deveObterTentativaParaCorrecaoETraduzirRespostas() {
        UUID tentativaId = UUID.randomUUID();
        UUID simuladoId = UUID.randomUUID();
        UUID alunoId = UUID.randomUUID();
        UUID questaoId = UUID.randomUUID();
        UUID alternativaId = UUID.randomUUID();

        String responseBody = """
                {
                  "tentativaId": "%s",
                  "simuladoId": "%s",
                  "alunoId": "%s",
                  "status": "SUBMETIDA",
                  "iniciadaEm": "2026-12-10T10:00:00Z",
                  "submetidaEm": "2026-12-10T10:25:00Z",
                  "confirmadaComQuestoesEmBranco": true,
                  "respostas": [
                    { "questaoId": "%s", "alternativaId": "%s" }
                  ]
                }
                """.formatted(tentativaId, simuladoId, alunoId, questaoId, alternativaId);

        mockServer.expect(requestTo("http://execucao-avaliacoes-service:8081/api/execucao/tentativas/" + tentativaId + "/para-correcao"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(responseBody, MediaType.APPLICATION_JSON));

        TentativaParaCorrecaoDto result = httpClient.obterTentativaParaCorrecao(tentativaId);

        assertThat(result.tentativaId()).isEqualTo(tentativaId);
        assertThat(result.status()).isEqualTo("SUBMETIDA");
        assertThat(result.confirmadaComQuestoesEmBranco()).isTrue();
        assertThat(result.respostas()).hasSize(1);
        assertThat(result.respostas().get(0).alternativaId()).isEqualTo(alternativaId);
        mockServer.verify();
    }

    @Test
    void deveConsultarTentativasEmAndamento() {
        UUID simuladoId = UUID.randomUUID();
        String responseBody = """
                {
                  "simuladoId": "%s",
                  "possuiTentativasEmAndamento": true
                }
                """.formatted(simuladoId);

        mockServer.expect(requestTo("http://execucao-avaliacoes-service:8081/api/execucao/simulados/" + simuladoId + "/tentativas-em-andamento"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(responseBody, MediaType.APPLICATION_JSON));

        assertThat(httpClient.possuiTentativasEmAndamento(simuladoId)).isTrue();
        mockServer.verify();
    }

    @Test
    void deveTraduzirErroHttpDoMicrosservicoPreservandoStatusEMensagem() {
        UUID tentativaId = UUID.randomUUID();
        String errorBody = """
                {
                  "status": 404,
                  "erro": "NAO_ENCONTRADO",
                  "mensagem": "Tentativa não encontrada.",
                  "timestamp": "2026-12-10T10:30:00Z"
                }
                """;

        mockServer.expect(requestTo("http://execucao-avaliacoes-service:8081/api/execucao/tentativas/" + tentativaId + "/para-correcao"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withStatus(HttpStatus.NOT_FOUND)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(errorBody));

        assertThatThrownBy(() -> httpClient.obterTentativaParaCorrecao(tentativaId))
                .isInstanceOf(ExecucaoIntegracaoException.class)
                .satisfies(ex -> {
                    ExecucaoIntegracaoException ie = (ExecucaoIntegracaoException) ex;
                    assertThat(ie.getStatus().value()).isEqualTo(404);
                    assertThat(ie.getCodigoErro()).isEqualTo("NAO_ENCONTRADO");
                    assertThat(ie.getMessage()).isEqualTo("Tentativa não encontrada.");
                });
        mockServer.verify();
    }

    @Test
    void deveTraduzirIndisponibilidadeDeRedePara503() {
        ClientHttpRequestFactory failingFactory = (uri, httpMethod) -> {
            throw new IOException("Connection refused");
        };
        RestClient failingClient = RestClient.builder()
                .baseUrl("http://localhost:8081")
                .requestFactory(failingFactory)
                .build();
        ExecucaoAvaliacaoHttpClient client = new ExecucaoAvaliacaoHttpClient(
                failingClient,
                new ExecucaoAclMapper(),
                objectMapper
        );

        assertThatThrownBy(() -> client.obterTentativaParaCorrecao(UUID.randomUUID()))
                .isInstanceOf(ExecucaoIntegracaoException.class)
                .hasCauseInstanceOf(ResourceAccessException.class)
                .satisfies(ex -> {
                    ExecucaoIntegracaoException ie = (ExecucaoIntegracaoException) ex;
                    assertThat(ie.getStatus().value()).isEqualTo(503);
                    assertThat(ie.getCodigoErro()).isEqualTo("SERVICO_EXECUCAO_INDISPONIVEL");
                    assertThat(ie.getMessage()).contains("Connection refused");
                });
    }
}
