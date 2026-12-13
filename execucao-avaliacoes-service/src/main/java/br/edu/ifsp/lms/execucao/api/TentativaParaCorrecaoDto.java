package br.edu.ifsp.lms.execucao.api;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record TentativaParaCorrecaoDto(
        UUID tentativaId,
        UUID simuladoId,
        UUID alunoId,
        String status,
        Instant iniciadaEm,
        Instant submetidaEm,
        boolean confirmadaComQuestoesEmBranco,
        List<RespostaRegistradaDto> respostas
) {
}
