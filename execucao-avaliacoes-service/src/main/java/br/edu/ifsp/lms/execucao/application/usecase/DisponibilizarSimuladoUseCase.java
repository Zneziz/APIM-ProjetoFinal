package br.edu.ifsp.lms.execucao.application.usecase;

import br.edu.ifsp.lms.execucao.api.DisponibilizarSimuladoCommand;
import br.edu.ifsp.lms.execucao.api.SimuladoDisponibilizadoDto;
import br.edu.ifsp.lms.execucao.application.gateway.SimuladoConfiguradoGateway;
import br.edu.ifsp.lms.execucao.domain.exception.SimuladoInvalidoException;
import br.edu.ifsp.lms.execucao.domain.model.AlternativaSimulado;
import br.edu.ifsp.lms.execucao.domain.model.QuestaoSimulado;
import br.edu.ifsp.lms.execucao.domain.model.SimuladoConfigurado;

import java.util.List;
import java.util.Objects;

public class DisponibilizarSimuladoUseCase {

    private final SimuladoConfiguradoGateway simuladoGateway;

    public DisponibilizarSimuladoUseCase(SimuladoConfiguradoGateway simuladoGateway) {
        this.simuladoGateway = Objects.requireNonNull(simuladoGateway);
    }

    public SimuladoDisponibilizadoDto executar(DisponibilizarSimuladoCommand command) {
        if (command == null) {
            throw new SimuladoInvalidoException("Dados do simulado são obrigatórios.");
        }

        List<QuestaoSimulado> questoes = (command.questoes() == null ? List.<br.edu.ifsp.lms.execucao.api.QuestaoDisponibilizadaDto>of() : command.questoes())
                .stream()
                .map(q -> new QuestaoSimulado(
                        q.questaoId(),
                        q.enunciado(),
                        (q.alternativas() == null ? List.<br.edu.ifsp.lms.execucao.api.AlternativaDisponibilizadaDto>of() : q.alternativas())
                                .stream()
                                .map(a -> new AlternativaSimulado(a.alternativaId(), a.texto()))
                                .toList()
                ))
                .toList();

        SimuladoConfigurado simulado = new SimuladoConfigurado(
                command.simuladoId(),
                command.disciplinaId(),
                command.titulo(),
                command.janelaInicio(),
                command.janelaFim(),
                questoes
        );

        SimuladoConfigurado salvo = simuladoGateway.salvar(simulado);
        return new SimuladoDisponibilizadoDto(
                salvo.getSimuladoId(),
                salvo.getDisciplinaId(),
                salvo.getTitulo(),
                salvo.getJanelaInicio(),
                salvo.getJanelaFim(),
                salvo.totalQuestoes()
        );
    }
}
