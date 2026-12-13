package br.edu.ifsp.lms.execucao.infrastructure.web.dto;

import br.edu.ifsp.lms.execucao.api.AlternativaDisponibilizadaDto;
import br.edu.ifsp.lms.execucao.api.DisponibilizarSimuladoCommand;
import br.edu.ifsp.lms.execucao.api.QuestaoDisponibilizadaDto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record DisponibilizarSimuladoRequest(
        @NotNull(message = "simuladoId é obrigatório")
        UUID simuladoId,
        @NotNull(message = "disciplinaId é obrigatório")
        UUID disciplinaId,
        @NotBlank(message = "título é obrigatório")
        String titulo,
        Instant janelaInicio,
        Instant janelaFim,
        @NotEmpty(message = "simulado deve conter ao menos uma questão")
        @Valid
        List<QuestaoRequest> questoes
) {
    public record QuestaoRequest(
            @NotNull(message = "questaoId é obrigatório")
            UUID questaoId,
            @NotBlank(message = "enunciado é obrigatório")
            String enunciado,
            @NotEmpty(message = "questão deve conter alternativas")
            @Valid
            List<AlternativaRequest> alternativas
    ) {
    }

    public record AlternativaRequest(
            @NotNull(message = "alternativaId é obrigatório")
            UUID alternativaId,
            @NotBlank(message = "texto da alternativa é obrigatório")
            String texto
    ) {
    }

    public DisponibilizarSimuladoCommand toCommand() {
        List<QuestaoDisponibilizadaDto> questoesCommand = questoes.stream()
                .map(q -> new QuestaoDisponibilizadaDto(
                        q.questaoId(),
                        q.enunciado(),
                        q.alternativas().stream()
                                .map(a -> new AlternativaDisponibilizadaDto(a.alternativaId(), a.texto()))
                                .toList()
                ))
                .toList();
        return new DisponibilizarSimuladoCommand(
                simuladoId,
                disciplinaId,
                titulo,
                janelaInicio,
                janelaFim,
                questoesCommand
        );
    }
}
