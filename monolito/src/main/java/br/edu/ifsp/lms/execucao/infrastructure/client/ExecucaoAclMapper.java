package br.edu.ifsp.lms.execucao.infrastructure.client;

import br.edu.ifsp.lms.execucao.api.*;
import br.edu.ifsp.lms.execucao.infrastructure.client.ExecucaoRemoteDtos.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Tradutor da Camada Anticorrupção (ACL): converte entre o contrato interno da porta
 * ExecucaoAvaliacaoPort e os payloads externos trafegados via HTTP com o execucao-avaliacoes-service.
 */
@Component
public class ExecucaoAclMapper {

    public RemoteDisponibilizarSimuladoRequest toRemoteRequest(DisponibilizarSimuladoCommand command) {
        List<RemoteQuestaoRequest> questoes = command.questoes() == null ? List.of() : command.questoes().stream()
                .map(q -> new RemoteQuestaoRequest(
                        q.questaoId(),
                        q.enunciado(),
                        q.alternativas() == null ? List.of() : q.alternativas().stream()
                                .map(a -> new RemoteAlternativaRequest(a.alternativaId(), a.texto()))
                                .toList()
                ))
                .toList();

        return new RemoteDisponibilizarSimuladoRequest(
                command.simuladoId(),
                command.disciplinaId(),
                command.titulo(),
                command.janelaInicio(),
                command.janelaFim(),
                questoes
        );
    }

    public SimuladoDisponibilizadoDto toSimuladoDisponibilizado(RemoteSimuladoDisponibilizadoPayload payload) {
        if (payload == null) {
            throw new ExecucaoIntegracaoException(
                    HttpStatus.BAD_GATEWAY,
                    "RESPOSTA_INVALIDA_EXECUCAO",
                    "Microsserviço de execução retornou payload vazio ao disponibilizar simulado."
            );
        }
        return new SimuladoDisponibilizadoDto(
                payload.simuladoId(),
                payload.disciplinaId(),
                payload.titulo(),
                payload.janelaInicio(),
                payload.janelaFim(),
                payload.totalQuestoes()
        );
    }

    public TentativaParaCorrecaoDto toTentativaParaCorrecao(RemoteTentativaParaCorrecaoPayload payload) {
        if (payload == null) {
            throw new ExecucaoIntegracaoException(
                    HttpStatus.BAD_GATEWAY,
                    "RESPOSTA_INVALIDA_EXECUCAO",
                    "Microsserviço de execução retornou payload vazio ao consultar tentativa para correção."
            );
        }
        List<RespostaRegistradaDto> respostas = payload.respostas() == null ? List.of() : payload.respostas().stream()
                .map(r -> new RespostaRegistradaDto(r.questaoId(), r.alternativaId()))
                .toList();

        return new TentativaParaCorrecaoDto(
                payload.tentativaId(),
                payload.simuladoId(),
                payload.alunoId(),
                payload.status(),
                payload.iniciadaEm(),
                payload.submetidaEm(),
                payload.confirmadaComQuestoesEmBranco(),
                respostas
        );
    }

    public boolean toPossuiTentativasEmAndamento(RemoteStatusTentativasPayload payload) {
        if (payload == null) {
            throw new ExecucaoIntegracaoException(
                    HttpStatus.BAD_GATEWAY,
                    "RESPOSTA_INVALIDA_EXECUCAO",
                    "Microsserviço de execução retornou payload vazio ao consultar tentativas em andamento."
            );
        }
        return payload.possuiTentativasEmAndamento();
    }
}
