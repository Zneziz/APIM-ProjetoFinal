package br.edu.ifsp.lms.execucao.infrastructure.client;

import br.edu.ifsp.lms.execucao.api.*;
import br.edu.ifsp.lms.execucao.infrastructure.client.ExecucaoRemoteDtos.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.util.UUID;

/**
 * Implementação HTTP (Fase 5) da porta ExecucaoAvaliacaoPort usando Spring RestClient
 * acoplada à Camada Anticorrupção (ExecucaoAclMapper).
 */
@Component
public class ExecucaoAvaliacaoHttpClient implements ExecucaoAvaliacaoPort {

    private final RestClient restClient;
    private final ExecucaoAclMapper aclMapper;
    private final ObjectMapper objectMapper;

    public ExecucaoAvaliacaoHttpClient(
            RestClient execucaoRestClient,
            ExecucaoAclMapper aclMapper,
            ObjectMapper objectMapper
    ) {
        this.restClient = execucaoRestClient;
        this.aclMapper = aclMapper;
        this.objectMapper = objectMapper;
    }

    @Override
    public SimuladoDisponibilizadoDto disponibilizarSimulado(DisponibilizarSimuladoCommand command) {
        try {
            RemoteSimuladoDisponibilizadoPayload payload = restClient.post()
                    .uri("/api/execucao/simulados")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(aclMapper.toRemoteRequest(command))
                    .retrieve()
                    .body(RemoteSimuladoDisponibilizadoPayload.class);
            return aclMapper.toSimuladoDisponibilizado(payload);
        } catch (RestClientResponseException ex) {
            throw traduzirErroHttp(ex, "disponibilizar simulado");
        } catch (ResourceAccessException ex) {
            throw traduzirIndisponibilidade(ex, "disponibilizar simulado");
        }
    }

    @Override
    public TentativaParaCorrecaoDto obterTentativaParaCorrecao(UUID tentativaId) {
        try {
            RemoteTentativaParaCorrecaoPayload payload = restClient.get()
                    .uri("/api/execucao/tentativas/{tentativaId}/para-correcao", tentativaId)
                    .retrieve()
                    .body(RemoteTentativaParaCorrecaoPayload.class);
            return aclMapper.toTentativaParaCorrecao(payload);
        } catch (RestClientResponseException ex) {
            throw traduzirErroHttp(ex, "obter tentativa para correção");
        } catch (ResourceAccessException ex) {
            throw traduzirIndisponibilidade(ex, "obter tentativa para correção");
        }
    }

    @Override
    public boolean possuiTentativasEmAndamento(UUID simuladoId) {
        try {
            RemoteStatusTentativasPayload payload = restClient.get()
                    .uri("/api/execucao/simulados/{simuladoId}/tentativas-em-andamento", simuladoId)
                    .retrieve()
                    .body(RemoteStatusTentativasPayload.class);
            return aclMapper.toPossuiTentativasEmAndamento(payload);
        } catch (RestClientResponseException ex) {
            throw traduzirErroHttp(ex, "verificar tentativas em andamento");
        } catch (ResourceAccessException ex) {
            throw traduzirIndisponibilidade(ex, "verificar tentativas em andamento");
        }
    }

    private ExecucaoIntegracaoException traduzirErroHttp(RestClientResponseException ex, String operacao) {
        HttpStatusCode statusRemoto = ex.getStatusCode();
        HttpStatusCode statusTraduzido = statusRemoto.is5xxServerError() ? HttpStatus.BAD_GATEWAY : statusRemoto;
        String codigo = "ERRO_REMOTO_EXECUCAO";
        String mensagem = "Erro ao " + operacao + " no serviço de execução (HTTP " + statusRemoto.value() + ").";

        String body = ex.getResponseBodyAsString();
        if (body != null && !body.isBlank()) {
            try {
                RemoteErrorPayload remoteError = objectMapper.readValue(body, RemoteErrorPayload.class);
                if (remoteError.erro() != null && !remoteError.erro().isBlank()) {
                    codigo = remoteError.erro();
                }
                if (remoteError.mensagem() != null && !remoteError.mensagem().isBlank()) {
                    mensagem = remoteError.mensagem();
                }
            } catch (Exception ignored) {
                // Mantém mensagem padrão quando o corpo remoto não segue o schema JSON esperado.
            }
        }

        return new ExecucaoIntegracaoException(statusTraduzido, codigo, mensagem, ex);
    }

    private ExecucaoIntegracaoException traduzirIndisponibilidade(ResourceAccessException ex, String operacao) {
        String detalhe = ex.getMostSpecificCause() != null
                ? ex.getMostSpecificCause().getMessage()
                : ex.getMessage();
        return new ExecucaoIntegracaoException(
                HttpStatus.SERVICE_UNAVAILABLE,
                "SERVICO_EXECUCAO_INDISPONIVEL",
                "Falha de comunicação ao " + operacao + " no execucao-avaliacoes-service: " + detalhe,
                ex
        );
    }
}
